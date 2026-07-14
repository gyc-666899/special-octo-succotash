package com.counselor.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class LoginRequest {
    @NotBlank(message = "工号不能为空")
    private String jobNo;

    @NotBlank(message = "密码不能为空")
    private String password;
}
