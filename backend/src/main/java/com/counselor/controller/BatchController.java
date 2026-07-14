package com.counselor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.counselor.dto.PageResult;
import com.counselor.dto.Result;
import com.counselor.entity.BatchRecord;
import com.counselor.entity.CollectionBatch;
import com.counselor.mapper.BatchRecordMapper;
import com.counselor.mapper.CollectionBatchMapper;
import com.counselor.util.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/batch")
public class BatchController {
    private final CollectionBatchMapper batchMapper;
    private final BatchRecordMapper recordMapper;

    public BatchController(CollectionBatchMapper batchMapper, BatchRecordMapper recordMapper) {
        this.batchMapper = batchMapper;
        this.recordMapper = recordMapper;
    }

    @GetMapping("/list")
    public Result<PageResult<Map<String, Object>>> list(@RequestParam(defaultValue = "1") Integer page,
                                                        @RequestParam(defaultValue = "10") Integer size,
                                                        @RequestParam(required = false) String keyword,
                                                        @RequestParam(required = false) Integer openOnly) {
        LambdaQueryWrapper<CollectionBatch> wrapper = new LambdaQueryWrapper<CollectionBatch>()
                .like(keyword != null && !keyword.trim().isEmpty(), CollectionBatch::getBatchName, keyword)
                .eq(openOnly != null && openOnly == 1, CollectionBatch::getIsOpen, 1)
                .orderByDesc(CollectionBatch::getCreateTime);
        Page<CollectionBatch> result = batchMapper.selectPage(new Page<>(page, size), wrapper);
        Map<Long, BatchRecord> recordMap = recordMapper.selectList(new LambdaQueryWrapper<BatchRecord>()
                        .eq(BatchRecord::getUserId, LoginUser.id()))
                .stream()
                .collect(Collectors.toMap(BatchRecord::getBatchId, item -> item, (left, right) -> left));
        return Result.ok(new PageResult<>(result.getTotal(), result.getRecords().stream().map(item -> {
            BatchRecord record = recordMap.get(item.getId());
            Map<String, Object> row = new HashMap<>();
            row.put("id", item.getId());
            row.put("batchName", item.getBatchName());
            row.put("startTime", item.getStartTime());
            row.put("endTime", item.getEndTime());
            row.put("isOpen", item.getIsOpen());
            row.put("recordStatus", record == null ? 1 : record.getStatus());
            row.put("rejectReason", record == null ? null : record.getRejectReason());
            row.put("submitTime", record == null ? null : record.getSubmitTime());
            return row;
        }).collect(Collectors.toList())));
    }

    @GetMapping("/{id}")
    public Result<CollectionBatch> detail(@PathVariable Long id) {
        return Result.ok(batchMapper.selectById(id));
    }
}
