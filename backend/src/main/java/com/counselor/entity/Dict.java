package com.counselor.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("dict")
public class Dict {
    private Integer id;
    private String type;
    private String label;
    private String value;
}
