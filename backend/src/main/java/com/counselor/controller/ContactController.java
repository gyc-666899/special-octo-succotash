package com.counselor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.counselor.dto.PageResult;
import com.counselor.dto.Result;
import com.counselor.entity.StudyExp;
import com.counselor.entity.User;
import com.counselor.entity.WorkExp;
import com.counselor.mapper.StudyExpMapper;
import com.counselor.mapper.UserMapper;
import com.counselor.mapper.WorkExpMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/contact")
public class ContactController {
    private final UserMapper userMapper;
    private final WorkExpMapper workExpMapper;
    private final StudyExpMapper studyExpMapper;

    public ContactController(UserMapper userMapper, WorkExpMapper workExpMapper, StudyExpMapper studyExpMapper) {
        this.userMapper = userMapper;
        this.workExpMapper = workExpMapper;
        this.studyExpMapper = studyExpMapper;
    }

    @GetMapping("/list")
    public Result<PageResult<User>> list(@RequestParam(defaultValue = "1") Integer page,
                                         @RequestParam(defaultValue = "10") Integer size,
                                         @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .and(keyword != null && !keyword.trim().isEmpty(), w -> w
                        .like(User::getName, keyword)
                        .or()
                        .like(User::getJobNo, keyword))
                .orderByAsc(User::getCollege)
                .orderByAsc(User::getName);
        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(new PageResult<>(result.getTotal(), result.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        Map<String, Object> data = new HashMap<>();
        data.put("user", userMapper.selectById(id));
        data.put("work", workExpMapper.selectList(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getUserId, id).orderByDesc(WorkExp::getStartDate)));
        data.put("study", studyExpMapper.selectList(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getUserId, id).orderByDesc(StudyExp::getInDate)));
        return Result.ok(data);
    }
}
