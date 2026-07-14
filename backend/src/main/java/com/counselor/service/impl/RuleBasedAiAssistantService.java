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
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;

@Service
@ConditionalOnProperty(prefix = "ai", name = "provider", havingValue = "local-rule", matchIfMissing = true)
public class RuleBasedAiAssistantService implements AiAssistantService {
    private final UserMapper userMapper;
    private final WorkExpMapper workExpMapper;
    private final StudyExpMapper studyExpMapper;
    private final BatchRecordMapper batchRecordMapper;

    public RuleBasedAiAssistantService(UserMapper userMapper,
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
        User user = userMapper.selectById(userId);
        List<WorkExp> work = workExpMapper.selectList(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getUserId, userId));
        List<StudyExp> study = studyExpMapper.selectList(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getUserId, userId));
        List<BatchRecord> records = batchRecordMapper.selectList(new LambdaQueryWrapper<BatchRecord>().eq(BatchRecord::getUserId, userId));

        int score = 100;
        List<String> risks = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        List<String> highlights = new ArrayList<>();

        score -= missing(user.getGender(), "性别", risks, suggestions);
        score -= missing(user.getPolitics(), "政治面貌", risks, suggestions);
        score -= missing(user.getHighestEdu(), "最高学历", risks, suggestions);
        score -= missing(user.getCampus(), "校区", risks, suggestions);
        score -= missing(user.getOfficeAddr(), "办公地点", risks, suggestions);
        score -= missing(user.getCertImg(), "证件照", risks, suggestions);
        score -= missing(user.getLifeImgs(), "生活照", risks, suggestions);
        if (work.isEmpty()) {
            score -= 14;
            risks.add("尚未维护工作经历，审批人员难以判断带教履历连续性。");
            suggestions.add("至少补充最近一段任职单位、带教年级、学生人数和任职类别。");
        } else {
            highlights.add("已维护 " + work.size() + " 条工作经历。");
        }
        if (study.isEmpty()) {
            score -= 10;
            risks.add("尚未维护学习经历，档案完整度不足。");
            suggestions.add("补充最高学历对应的院校、专业、入学和毕业时间。");
        } else {
            highlights.add("已维护 " + study.size() + " 条学习经历。");
        }
        boolean rejected = records.stream().anyMatch(item -> item.getStatus() != null && item.getStatus() == 4);
        if (rejected) {
            score -= 8;
            suggestions.add("存在驳回记录，建议优先查看驳回原因并重新提交。");
        }

        AiDtos.ProfileReport report = new AiDtos.ProfileReport();
        report.setScore(Math.max(score, 0));
        report.setLevel(report.getScore() >= 90 ? "优秀" : report.getScore() >= 75 ? "良好" : report.getScore() >= 60 ? "待完善" : "高风险");
        report.setHighlights(highlights.isEmpty() ? Arrays.asList("基础档案已建立，可继续完善细节。") : highlights);
        report.setRisks(risks);
        report.setSuggestions(suggestions.isEmpty() ? Arrays.asList("当前档案较完整，提交前请核对照片和经历时间线。") : suggestions);
        return report;
    }

    @Override
    public AiDtos.TextResult polish(AiDtos.TextRequest request) {
        String text = request.getText() == null ? "" : request.getText().trim();
        String scene = request.getScene() == null ? "填报说明" : request.getScene();
        String polished = text;
        List<String> reasons = new ArrayList<>();
        if (text.isEmpty()) {
            polished = "请补充具体事实、时间范围、涉及对象和处理结果，便于审核人员快速判断。";
            reasons.add("原文为空，生成了可填写提示。");
        } else {
            polished = text.replace("我", "本人")
                    .replace("很多", "较多")
                    .replace("挺好", "较好")
                    .replace("不好", "需进一步完善");
            if (!polished.endsWith("。") && !polished.endsWith(".") && !polished.endsWith("！")) {
                polished += "。";
            }
            polished = "【" + scene + "】" + polished;
            reasons.add("统一为正式书面表达。");
            reasons.add("补充了业务场景标签，便于审批记录归档。");
        }
        AiDtos.TextResult result = new AiDtos.TextResult();
        result.setOriginal(text);
        result.setPolished(polished);
        result.setReasons(reasons);
        return result;
    }

    @Override
    public AiDtos.AssistantAnswer answer(Long userId, AiDtos.AssistantRequest request) {
        AiDtos.ProfileReport report = profileReport(userId);
        String question = request.getQuestion() == null ? "" : request.getQuestion();
        StringJoiner joiner = new StringJoiner("；");
        report.getSuggestions().forEach(joiner::add);

        AiDtos.AssistantAnswer answer = new AiDtos.AssistantAnswer();
        if (question.contains("驳回")) {
            answer.setAnswer("建议先进入审批记录查看驳回原因，再回到填报页修改对应字段。当前系统判断：" + joiner);
            answer.setRecommendedActions(Arrays.asList("查看审批记录", "修改基础信息或经历", "重新提交审核"));
        } else if (question.contains("照片") || question.contains("上传")) {
            answer.setAnswer("照片请使用 jpg/png，单张不超过 10MB。证件照建议正面清晰，生活照最多 5 张。");
            answer.setRecommendedActions(Arrays.asList("上传证件照", "补充生活照", "保存基础信息"));
        } else {
            answer.setAnswer("当前档案完整度为 " + report.getScore() + " 分，等级：" + report.getLevel() + "。优先建议：" + joiner);
            answer.setRecommendedActions(Arrays.asList("查看 AI 档案体检", "完善缺失字段", "提交批次审核"));
        }
        return answer;
    }

    private int missing(String value, String label, List<String> risks, List<String> suggestions) {
        if (value == null || value.trim().isEmpty()) {
            risks.add(label + "未填写。");
            suggestions.add("补充" + label + "，提升档案完整度。");
            return 8;
        }
        return 0;
    }
}
