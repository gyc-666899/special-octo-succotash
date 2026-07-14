package com.counselor.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class RegisterRequest {
    @NotBlank(message = "工号不能为空")
    private String jobNo;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String college;
    private String gender;
    private String politics;
    private String highestEdu;
    private String campus;
    private String officeAddr;
    private String phone;
    private String email;
    private Integer age;
}
