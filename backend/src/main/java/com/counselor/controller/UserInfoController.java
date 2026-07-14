package com.counselor.controller;

import com.counselor.dto.Result;
import com.counselor.entity.User;
import com.counselor.mapper.UserMapper;
import com.counselor.util.InputSanitizer;
import com.counselor.util.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserInfoController {
    private final UserMapper userMapper;

    public UserInfoController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @GetMapping("/me")
    public Result<User> me() {
        return Result.ok(userMapper.selectById(LoginUser.id()));
    }

    @PutMapping("/me")
    public Result<User> save(@RequestBody User input) {
        input.setId(LoginUser.id());
        input.setJobNo(null);
        input.setPassword(null);
        input.setRole(null);
        input.setName(InputSanitizer.limit(input.getName(), 20));
        input.setCollege(InputSanitizer.limit(input.getCollege(), 50));
        input.setGender(InputSanitizer.limit(input.getGender(), 6));
        input.setPolitics(InputSanitizer.limit(input.getPolitics(), 30));
        input.setHighestEdu(InputSanitizer.limit(input.getHighestEdu(), 50));
        input.setCampus(InputSanitizer.limit(input.getCampus(), 30));
        input.setOfficeAddr(InputSanitizer.limit(input.getOfficeAddr(), 100));
        input.setPhone(InputSanitizer.limit(input.getPhone(), 30));
        input.setEmail(InputSanitizer.limit(input.getEmail(), 100));
        if (input.getAge() != null && (input.getAge() < 18 || input.getAge() > 80)) {
            throw new IllegalArgumentException("年龄需在 18 到 80 之间");
        }
        input.setCertImg(InputSanitizer.limit(input.getCertImg(), 255));
        input.setLifeImgs(InputSanitizer.limit(input.getLifeImgs(), 2000));
        userMapper.updateById(input);
        return Result.ok(userMapper.selectById(LoginUser.id()));
    }
}
