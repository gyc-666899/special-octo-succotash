package com.counselor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.counselor.dto.Result;
import com.counselor.entity.UpdateRecord;
import com.counselor.mapper.UpdateRecordMapper;
import com.counselor.util.InputSanitizer;
import com.counselor.util.LoginUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/change")
public class ChangeController {
    private final UpdateRecordMapper updateRecordMapper;
    private final ObjectMapper objectMapper;

    public ChangeController(UpdateRecordMapper updateRecordMapper, ObjectMapper objectMapper) {
        this.updateRecordMapper = updateRecordMapper;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/list")
    public Result<List<UpdateRecord>> list() {
        return Result.ok(updateRecordMapper.selectList(new LambdaQueryWrapper<UpdateRecord>()
                .eq(UpdateRecord::getUserId, LoginUser.id())
                .orderByDesc(UpdateRecord::getCreateTime)));
    }

    @GetMapping("/{id}")
    public Result<UpdateRecord> detail(@PathVariable Long id) {
        return Result.ok(updateRecordMapper.selectOne(new LambdaQueryWrapper<UpdateRecord>()
                .eq(UpdateRecord::getId, id)
                .eq(UpdateRecord::getUserId, LoginUser.id())));
    }

    @PostMapping
    public Result<UpdateRecord> submit(@RequestBody Map<String, Object> payload) {
        UpdateRecord record = new UpdateRecord();
        record.setUserId(LoginUser.id());
        record.setChangeContent(InputSanitizer.limit(serializePayload(payload), 2000));
        record.setStatus(1);
        record.setCreateTime(LocalDateTime.now());
        updateRecordMapper.insert(record);
        return Result.ok(record);
    }

    private String serializePayload(Map<String, Object> payload) {
        if (payload.containsKey("changeContent") && payload.size() == 1) {
            return InputSanitizer.limit(String.valueOf(payload.get("changeContent")), 2000);
        }
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception ex) {
            return String.valueOf(payload);
        }
    }
}
