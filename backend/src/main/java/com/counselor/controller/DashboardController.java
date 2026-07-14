package com.counselor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.counselor.dto.AiDtos;
import com.counselor.dto.Result;
import com.counselor.entity.Announcement;
import com.counselor.entity.BatchRecord;
import com.counselor.entity.CollectionBatch;
import com.counselor.mapper.AnnouncementMapper;
import com.counselor.mapper.BatchRecordMapper;
import com.counselor.mapper.CollectionBatchMapper;
import com.counselor.service.AiAssistantService;
import com.counselor.util.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    private final CollectionBatchMapper batchMapper;
    private final BatchRecordMapper recordMapper;
    private final AnnouncementMapper announcementMapper;
    private final AiAssistantService aiAssistantService;

    public DashboardController(CollectionBatchMapper batchMapper,
                               BatchRecordMapper recordMapper,
                               AnnouncementMapper announcementMapper,
                               AiAssistantService aiAssistantService) {
        this.batchMapper = batchMapper;
        this.recordMapper = recordMapper;
        this.announcementMapper = announcementMapper;
        this.aiAssistantService = aiAssistantService;
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        Long userId = LoginUser.id();
        LocalDateTime now = LocalDateTime.now();
        List<BatchRecord> records = recordMapper.selectList(new LambdaQueryWrapper<BatchRecord>()
                .eq(BatchRecord::getUserId, userId));
        long pending = records.stream().filter(item -> item.getStatus() != null && item.getStatus() == 2).count();
        long rejected = records.stream().filter(item -> item.getStatus() != null && item.getStatus() == 4).count();
        long passed = records.stream().filter(item -> item.getStatus() != null && item.getStatus() == 3).count();
        Long openBatch = batchMapper.selectCount(new LambdaQueryWrapper<CollectionBatch>()
                .eq(CollectionBatch::getIsOpen, 1)
                .le(CollectionBatch::getStartTime, now)
                .ge(CollectionBatch::getEndTime, now));
        AiDtos.ProfileReport report = aiAssistantService.profileReport(userId);
        List<Announcement> announcements = announcementMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .orderByDesc(Announcement::getIsTop)
                .orderByDesc(Announcement::getPublishTime)
                .last("limit 3"));

        Map<String, Object> data = new HashMap<>();
        data.put("openBatch", openBatch);
        data.put("pending", pending);
        data.put("rejected", rejected);
        data.put("passed", passed);
        data.put("profileScore", report.getScore());
        data.put("profileLevel", report.getLevel());
        data.put("primarySuggestion", report.getSuggestions().isEmpty() ? "" : report.getSuggestions().get(0));
        data.put("announcements", announcements);
        return Result.ok(data);
    }
}
