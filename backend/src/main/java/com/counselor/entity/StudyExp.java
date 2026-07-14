package com.counselor.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("study_exp")
public class StudyExp {
    private Long id;
    private Long userId;
    private String eduType;
    private String school;
    private String major;
    private LocalDate inDate;
    private LocalDate outDate;
}
