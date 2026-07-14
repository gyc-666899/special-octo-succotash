package com.counselor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.counselor.dto.Result;
import com.counselor.entity.StudyExp;
import com.counselor.entity.WorkExp;
import com.counselor.mapper.StudyExpMapper;
import com.counselor.mapper.WorkExpMapper;
import com.counselor.util.LoginUser;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exp")
public class ExpController {
    private final WorkExpMapper workExpMapper;
    private final StudyExpMapper studyExpMapper;

    public ExpController(WorkExpMapper workExpMapper, StudyExpMapper studyExpMapper) {
        this.workExpMapper = workExpMapper;
        this.studyExpMapper = studyExpMapper;
    }

    @GetMapping("/list")
    public Result<Map<String, Object>> list() {
        Long userId = LoginUser.id();
        List<WorkExp> work = workExpMapper.selectList(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getUserId, userId).orderByDesc(WorkExp::getStartDate));
        List<StudyExp> study = studyExpMapper.selectList(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getUserId, userId).orderByDesc(StudyExp::getInDate));
        Map<String, Object> data = new HashMap<>();
        data.put("work", work);
        data.put("study", study);
        return Result.ok(data);
    }

    @PostMapping("/work")
    public Result<WorkExp> addWork(@RequestBody WorkExp exp) {
        exp.setId(null);
        exp.setUserId(LoginUser.id());
        workExpMapper.insert(exp);
        return Result.ok(exp);
    }

    @PutMapping("/work/{id}")
    public Result<WorkExp> updateWork(@PathVariable Long id, @RequestBody WorkExp exp) {
        exp.setId(id);
        exp.setUserId(LoginUser.id());
        workExpMapper.updateById(exp);
        return Result.ok(workExpMapper.selectById(id));
    }

    @DeleteMapping("/work/{id}")
    public Result<Void> deleteWork(@PathVariable Long id) {
        workExpMapper.delete(new LambdaQueryWrapper<WorkExp>().eq(WorkExp::getId, id).eq(WorkExp::getUserId, LoginUser.id()));
        return Result.ok();
    }

    @PostMapping("/study")
    public Result<StudyExp> addStudy(@RequestBody StudyExp exp) {
        exp.setId(null);
        exp.setUserId(LoginUser.id());
        studyExpMapper.insert(exp);
        return Result.ok(exp);
    }

    @PutMapping("/study/{id}")
    public Result<StudyExp> updateStudy(@PathVariable Long id, @RequestBody StudyExp exp) {
        exp.setId(id);
        exp.setUserId(LoginUser.id());
        studyExpMapper.updateById(exp);
        return Result.ok(studyExpMapper.selectById(id));
    }

    @DeleteMapping("/study/{id}")
    public Result<Void> deleteStudy(@PathVariable Long id) {
        studyExpMapper.delete(new LambdaQueryWrapper<StudyExp>().eq(StudyExp::getId, id).eq(StudyExp::getUserId, LoginUser.id()));
        return Result.ok();
    }
}
