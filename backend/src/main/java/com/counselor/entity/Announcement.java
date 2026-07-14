package com.counselor.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("announcement")
public class Announcement {
    private Long id;
    private String title;
    private String content;
    private String level;
    private Integer isTop;
    private LocalDateTime publishTime;
}
