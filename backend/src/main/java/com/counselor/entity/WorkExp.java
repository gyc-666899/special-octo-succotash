package com.counselor.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("work_exp")
public class WorkExp {
    private Long id;
    private Long userId;
    private String unit;
    private LocalDate startDate;
    private LocalDate endDate;
    private String workType;
    private String studentType;
    private Integer studentCount;
    private String grade;
}
