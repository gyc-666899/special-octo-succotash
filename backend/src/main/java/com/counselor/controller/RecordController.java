package com.counselor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.counselor.dto.Result;
import com.counselor.entity.BatchRecord;
import com.counselor.entity.CollectionBatch;
import com.counselor.entity.StudyExp;
import com.counselor.entity.User;
import com.counselor.entity.WorkExp;
import com.counselor.mapper.BatchRecordMapper;
import com.counselor.mapper.CollectionBatchMapper;
import com.counselor.mapper.StudyExpMapper;
import com.counselor.mapper.UserMapper;
import com.counselor.mapper.WorkExpMapper;
import com.counselor.util.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/record")
public class RecordController {
    private final BatchRecordMapper recordMapper;
    private final CollectionBatchMapper batchMapper;
    private final UserMapper userMapper;
    private final WorkExpMapper workExpMapper;
    private final StudyExpMapper studyExpMapper;

    public RecordController(BatchRecordMapper recordMapper,
                            CollectionBatchMapper batchMapper,
                            UserMapper userMapper,
                            WorkExpMapper workExpMapper,
                            StudyExpMapper studyExpMapper) {
        this.recordMapper = recordMapper;
        this.batchMapper = batchMapper;
        this.userMapper = userMapper;
        this.workExpMapper = workExpMapper;
        this.studyExpMapper = studyExpMapper;
    }

    @GetMapping("/batch")
    public Result<List<Map<String, Object>>> batchRecords() {
        List<BatchRecord> records = recordMapper.selectList(new LambdaQueryWrapper<BatchRecord>()
                .eq(BatchRecord::getUserId, LoginUser.id())
                .orderByDesc(BatchRecord::getSubmitTime));
        List<Long> batchIds = records.stream().map(BatchRecord::getBatchId).collect(Collectors.toList());
        Map<Long, CollectionBatch> batchMap = batchIds.isEmpty()
                ? new HashMap<>()
                : batchMapper.selectBatchIds(batchIds).stream().collect(Collectors.toMap(CollectionBatch::getId, item -> item));
        return Result.ok(records.stream().map(item -> {
            CollectionBatch batch = batchMap.get(item.getBatchId());
            Map<String, Object> row = new HashMap<>();
            row.put("id", item.getId());
            row.put("batchId", item.getBatchId());
            row.put("batchName", batch == null ? "批次 #" + item.getBatchId() : batch.getBatchName());
            row.put("status", item.getStatus());
            row.put("rejectReason", item.getRejectReason());
            row.put("submitTime", item.getSubmitTime());
            return row;
        }).collect(Collectors.toList()));
    }

    @GetMapping("/batch/{batchId}")
    public Result<BatchRecord> current(@PathVariable Long batchId) {
        return Result.ok(findOrCreate(batchId));
    }

    @PostMapping("/submit/{batchId}")
    public Result<BatchRecord> submit(@PathVariable Long batchId) {
        validateProfileBeforeSubmit();
        BatchRecord record = findOrCreate(batchId);
        record.setStatus(2);
        record.setRejectReason(null);
        record.setSubmitTime(LocalDateTime.now());
        recordMapper.updateById(record);
        return Result.ok(record);
    }

    @PostMapping("/cancel/{batchId}")
    public Result<BatchRecord> cancel(@PathVariable Long batchId) {
        BatchRecord record = findOrCreate(batchId);
        record.setStatus(1);
        record.setSubmitTime(null);
        recordMapper.updateById(record);
        return Result.ok(record);
    }

    private BatchRecord findOrCreate(Long batchId) {
        BatchRecord record = recordMapper.selectOne(new LambdaQueryWrapper<BatchRecord>()
                .eq(BatchRecord::getUserId, LoginUser.id())
                .eq(BatchRecord::getBatchId, batchId));
        if (record != null) {
            return record;
        }
        record = new BatchRecord();
        record.setUserId(LoginUser.id());
        record.setBatchId(batchId);
        record.setStatus(1);
        recordMapper.insert(record);
        return record;
    }

    private void validateProfileBeforeSubmit() {
        Long userId = LoginUser.id();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("登录用户不存在");
        }
        if (isBlank(user.getName()) || isBlank(user.getCollege()) || isBlank(user.getGender())
                || isBlank(user.getPolitics()) || isBlank(user.getHighestEdu())
                || isBlank(user.getCampus()) || isBlank(user.getOfficeAddr())) {
            throw new IllegalArgumentException("请先完善基础信息后再提交审核");
        }
        if (isBlank(user.getCertImg())) {
            throw new IllegalArgumentException("请上传证件照后再提交审核");
        }
        Long workCount = workExpMapper.selectCount(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getUserId, userId));
        if (workCount == null || workCount == 0) {
            throw new IllegalArgumentException("请至少维护一条工作经历后再提交审核");
        }
        Long studyCount = studyExpMapper.selectCount(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getUserId, userId));
        if (studyCount == null || studyCount == 0) {
            throw new IllegalArgumentException("请至少维护一条学习经历后再提交审核");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
