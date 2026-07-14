package com.counselor.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("collection_batch")
public class CollectionBatch {
    private Long id;
    private String batchName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer isOpen;
    private LocalDateTime createTime;
}
