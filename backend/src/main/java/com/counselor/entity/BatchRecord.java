package com.counselor.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("batch_record")
public class BatchRecord {
    private Long id;
    private Long userId;
    private Long batchId;
    private Integer status;
    private String rejectReason;
    private LocalDateTime submitTime;
}
