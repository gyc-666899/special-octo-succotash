package com.counselor.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    private Long id;
    private String jobNo;
    @JsonIgnore
    private String password;
    private String name;
    private String college;
    private String gender;
    private String politics;
    private String highestEdu;
    private String campus;
    private String officeAddr;
    private String phone;
    private String email;
    private Integer age;
    private String certImg;
    private String lifeImgs;
    private String role;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
