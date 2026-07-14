package com.counselor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.counselor.dto.AiDtos;
import com.counselor.entity.BatchRecord;
import com.counselor.entity.StudyExp;
import com.counselor.entity.User;
import com.counselor.entity.WorkExp;
import com.counselor.mapper.BatchRecordMapper;
import com.counselor.mapper.StudyExpMapper;
import com.counselor.mapper.UserMapper;
import com.counselor.mapper.WorkExpMapper;
import com.counselor.service.AiAssistantService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;

@Service
@ConditionalOnProperty(prefix = "ai", name = "provider", havingValue = "deepseek")
public class DeepSeekAiAssistantService implements AiAssistantService {
    private final UserMapper userMapper;
    private final WorkExpMapper workExpMapper;
    private final StudyExpMapper studyExpMapper;
    private final BatchRecordMapper batchRecordMapper;
    private final RestTemplate restTemplate = createRestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<Long, CacheEntry> profileCache = new ConcurrentHashMap<>();

    @Value("${ai.api-key:}")
    private String apiKey;

    @Value("${ai.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${ai.model:deepseek-v4-flash}")
    private String model;

    @Value("${ai.profile-cache-ttl-ms:180000}")
    private long profileCacheTtlMs;

    public DeepSeekAiAssistantService(UserMapper userMapper,
                                      WorkExpMapper workExpMapper,
                                      StudyExpMapper studyExpMapper,
                                      BatchRecordMapper batchRecordMapper) {
        this.userMapper = userMapper;
        this.workExpMapper = workExpMapper;
        this.studyExpMapper = studyExpMapper;
        this.batchRecordMapper = batchRecordMapper;
    }

    @Override
    public AiDtos.ProfileReport profileReport(Long userId) {
        CacheEntry cached = profileCache.get(userId);
        long now = System.currentTimeMillis();
        if (cached != null && now - cached.createdAt <= profileCacheTtlMs) {
            return cached.report;
        }
        User user = userMapper.selectById(userId);
        List<WorkExp> work = workExpMapper.selectList(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getUserId, userId));
        List<StudyExp> study = studyExpMapper.selectList(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getUserId, userId));
        List<BatchRecord> records = batchRecordMapper.selectList(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getUserId, userId));

        int score = baseScore(user, work, study, records);
        String prompt = "请作为高校辅导员信息管理系统的档案质检助手，基于以下数据给出3条亮点、3条风险、3条改进建议。"
                + "请只输出简洁中文，不要输出Markdown。档案数据："
                + summarize(user, work, study, records);
        String aiText = chat("你是严谨的高校人事档案质检助手。", prompt);

        AiDtos.ProfileReport report = new AiDtos.ProfileReport();
        report.setScore(score);
        report.setLevel(score >= 90 ? "优秀" : score >= 75 ? "良好" : score >= 60 ? "待完善" : "高风险");
        report.setHighlights(Arrays.asList("DeepSeek 已参与档案分析。", "当前工作经历 " + work.size() + " 条，学习经历 " + study.size() + " 条。"));
        report.setRisks(extractLines(aiText, "风险", "请检查照片、经历时间线和驳回记录。"));
        report.setSuggestions(extractLines(aiText, "建议", "建议补充缺失字段并重新提交审核。"));
        profileCache.put(userId, new CacheEntry(report, now));
        return report;
    }

    @Override
    public AiDtos.TextResult polish(AiDtos.TextRequest request) {
        String text = request.getText() == null ? "" : request.getText().trim();
        String scene = request.getScene() == null ? "填报说明" : request.getScene();
        String prompt = "请将以下" + scene + "润色成正式、简洁、适合高校内部审批系统归档的中文表达。只返回润色后的正文：\n" + text;
        String polished = chat("你是高校行政审批文本润色助手。", prompt);
        AiDtos.TextResult result = new AiDtos.TextResult();
        result.setOriginal(text);
        result.setPolished(polished);
        result.setReasons(Arrays.asList("调用 DeepSeek 生成正式表达。", "保留原意并提升审批归档可读性。"));
        return result;
    }

    @Override
    public AiDtos.AssistantAnswer answer(Long userId, AiDtos.AssistantRequest request) {
        String question = request.getQuestion() == null ? "" : request.getQuestion().trim();
        String prompt = "当前用户档案摘要：" + summarizeUser(userId) + "\n用户问题：" + question
                + "\n请给出简短答复，并列出3个下一步操作。";
        String answerText = chat("你是辅导员信息管理系统的业务助手。", prompt);
        AiDtos.AssistantAnswer answer = new AiDtos.AssistantAnswer();
        answer.setAnswer(answerText);
        answer.setRecommendedActions(Arrays.asList("完善基础信息", "查看审批记录", "必要时重新提交审核"));
        return answer;
    }

    private String chat(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "DeepSeek API Key 未配置。请设置环境变量 DEEPSEEK_API_KEY 后重启后端。";
        }
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(message("system", systemPrompt));
            messages.add(message("user", userPrompt));

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("stream", false);
            body.put("temperature", 0.3);

            String url = baseUrl.replaceAll("/+$", "") + "/chat/completions";
            String json = restTemplate.postForObject(url, new HttpEntity<>(body, headers), String.class);
            JsonNode root = objectMapper.readTree(json);
            return root.path("choices").path(0).path("message").path("content").asText("DeepSeek 未返回内容。").trim();
        } catch (Exception ex) {
            return "DeepSeek 调用失败：" + ex.getMessage();
        }
    }

    private Map<String, String> message(String role, String content) {
        Map<String, String> message = new HashMap<>();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    private int baseScore(User user, List<WorkExp> work, List<StudyExp> study, List<BatchRecord> records) {
        int score = 100;
        score -= blank(user.getGender()) ? 8 : 0;
        score -= blank(user.getPolitics()) ? 8 : 0;
        score -= blank(user.getHighestEdu()) ? 8 : 0;
        score -= blank(user.getCampus()) ? 8 : 0;
        score -= blank(user.getOfficeAddr()) ? 8 : 0;
        score -= blank(user.getCertImg()) ? 8 : 0;
        score -= blank(user.getLifeImgs()) ? 8 : 0;
        score -= work.isEmpty() ? 14 : 0;
        score -= study.isEmpty() ? 10 : 0;
        score -= records.stream().anyMatch(item -> item.getStatus() != null && item.getStatus() == 4) ? 8 : 0;
        return Math.max(score, 0);
    }

    private String summarizeUser(Long userId) {
        User user = userMapper.selectById(userId);
        List<WorkExp> work = workExpMapper.selectList(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getUserId, userId));
        List<StudyExp> study = studyExpMapper.selectList(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getUserId, userId));
        List<BatchRecord> records = batchRecordMapper.selectList(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getUserId, userId));
        return summarize(user, work, study, records);
    }

    private String summarize(User user, List<WorkExp> work, List<StudyExp> study, List<BatchRecord> records) {
        StringJoiner joiner = new StringJoiner("；");
        joiner.add("姓名=" + user.getName());
        joiner.add("学院=" + user.getCollege());
        joiner.add("政治面貌=" + user.getPolitics());
        joiner.add("最高学历=" + user.getHighestEdu());
        joiner.add("校区=" + user.getCampus());
        joiner.add("办公地点=" + user.getOfficeAddr());
        joiner.add("工作经历数量=" + work.size());
        joiner.add("学习经历数量=" + study.size());
        joiner.add("审批记录数量=" + records.size());
        return joiner.toString();
    }

    private List<String> extractLines(String text, String keyword, String fallback) {
        if (text == null || text.trim().isEmpty()) {
            return Arrays.asList(fallback);
        }
        String[] parts = text.replace("；", "\n").replace("。", "\n").split("\\n");
        List<String> lines = new ArrayList<>();
        for (String part : parts) {
            String line = part.replaceAll("^[0-9一二三四五六七八九十、.\\-\\s]+", "").trim();
            if (!line.isEmpty()) {
                lines.add(line);
            }
            if (lines.size() >= 3) {
                break;
            }
        }
        return lines.isEmpty() ? Arrays.asList(fallback) : lines;
    }

    private boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(20000);
        return new RestTemplate(factory);
    }

    private static class CacheEntry {
        private final AiDtos.ProfileReport report;
        private final long createdAt;

        private CacheEntry(AiDtos.ProfileReport report, long createdAt) {
            this.report = report;
            this.createdAt = createdAt;
        }
    }
}
