package com.counselor.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.counselor.dto.LoginRequest;
import com.counselor.dto.RegisterRequest;
import com.counselor.entity.User;
import com.counselor.mapper.UserMapper;
import com.counselor.service.AuthService;
import com.counselor.util.InputSanitizer;
import com.counselor.util.JwtUtil;
import com.counselor.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class AuthServiceImpl implements AuthService {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(1[3-9]\\d{9}|0\\d{2,3}-?\\d{7,8})$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Set<String> GENDER_OPTIONS = Set.of("男", "女");
    private static final Set<String> EDU_OPTIONS = Set.of("专科", "本科", "硕士");

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserMapper userMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Map<String, Object> login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getJobNo, request.getJobNo()));
        if (user == null || !PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("工号或密码错误");
        }
        if (PasswordUtil.isLegacyMd5(user.getPassword())) {
            User upgrade = new User();
            upgrade.setId(user.getId());
            upgrade.setPassword(PasswordUtil.encode(request.getPassword()));
            userMapper.updateById(upgrade);
            user.setPassword(upgrade.getPassword());
        }
        return tokenResult(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> register(RegisterRequest request) {
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new IllegalArgumentException("密码至少 6 位");
        }
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getJobNo, request.getJobNo()));
        if (exists != null && exists > 0) {
            throw new IllegalArgumentException("该工号已注册");
        }
        validateRegister(request);
        User user = new User();
        user.setJobNo(InputSanitizer.limit(request.getJobNo(), 30));
        user.setName(InputSanitizer.limit(request.getName(), 20));
        user.setPassword(PasswordUtil.encode(request.getPassword()));
        user.setCollege(InputSanitizer.limit(request.getCollege(), 50));
        user.setGender(InputSanitizer.limit(request.getGender(), 6));
        user.setPolitics(InputSanitizer.limit(request.getPolitics(), 30));
        user.setHighestEdu(InputSanitizer.limit(request.getHighestEdu(), 50));
        user.setCampus(InputSanitizer.limit(request.getCampus(), 30));
        user.setOfficeAddr(InputSanitizer.limit(request.getOfficeAddr(), 100));
        user.setPhone(InputSanitizer.limit(request.getPhone(), 30));
        user.setEmail(InputSanitizer.limit(request.getEmail(), 100));
        user.setAge(normalizeAge(request.getAge()));
        user.setRole("COUNSELOR");
        userMapper.insert(user);
        return tokenResult(user);
    }

    private void validateRegister(RegisterRequest request) {
        String gender = InputSanitizer.text(request.getGender());
        if (gender == null || !GENDER_OPTIONS.contains(gender)) {
            throw new IllegalArgumentException("请选择正确的性别");
        }
        String highestEdu = InputSanitizer.text(request.getHighestEdu());
        if (highestEdu == null || !EDU_OPTIONS.contains(highestEdu)) {
            throw new IllegalArgumentException("请选择正确的最高学历");
        }
        String phone = InputSanitizer.text(request.getPhone());
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalArgumentException("联系电话格式有误");
        }
        String email = InputSanitizer.text(request.getEmail());
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("电子邮件格式有误");
        }
    }

    private Integer normalizeAge(Integer age) {
        if (age == null) {
            return null;
        }
        if (age < 18 || age > 80) {
            throw new IllegalArgumentException("年龄需在 18 到 80 之间");
        }
        return age;
    }

    private Map<String, Object> tokenResult(User user) {
        Map<String, Object> data = new HashMap<>();
        data.put("token", jwtUtil.createToken(user.getId(), user.getJobNo(), user.getRole()));
        data.put("user", user);
        return data;
    }
}
