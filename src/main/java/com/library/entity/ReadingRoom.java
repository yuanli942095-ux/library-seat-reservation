package com.library.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("reading_room")
public class ReadingRoom {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer floorNo;
    private LocalDateTime createTime;
}
