package com.smartcampus.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_course")
public class SysCourse {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String courseName;
    private String teacherName;
    private String location;

    // 1=Mon, ..., 7=Sun
    private Integer dayOfWeek;

    private Integer periodStart;
    private Integer periodEnd;

    private Long studentId;

    private LocalDateTime createTime;
}
