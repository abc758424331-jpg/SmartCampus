package com.smartcampus.backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("sys_teacher")
public class SysTeacher {
    @TableId(type = IdType.AUTO)
    private Long id;

    // Base Auth Fields
    private String username;
    private String password;
    private String realName;
    private String avatar;
    private String roleKey;

    // Profile Fields
    private String employeeNumber;
    private String title;
    private String college;
}
