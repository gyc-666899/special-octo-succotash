package com.counselor.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("update_record")
public class UpdateRecord {
    private Long id;
    private Long userId;
    private String changeContent;
    private Integer status;
    private String rejectReason;
    private LocalDateTime createTime;
}
