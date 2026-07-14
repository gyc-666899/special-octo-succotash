package com.counselor.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.counselor.dto.Result;
import com.counselor.entity.Dict;
import com.counselor.mapper.DictMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dict")
public class DictController {
    private final DictMapper dictMapper;

    public DictController(DictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    @GetMapping("/{type}")
    public Result<List<Dict>> list(@PathVariable String type) {
        return Result.ok(dictMapper.selectList(new LambdaQueryWrapper<Dict>().eq(Dict::getType, type)));
    }
}
