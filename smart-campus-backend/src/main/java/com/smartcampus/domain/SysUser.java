package com.smartcampus.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 模块一：系统基础与权限 - 用户表
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 学号/工号
     */
    private String username;

    private String password;

    private String realName;

    /**
     * admin, teacher, student
     */
    private String roleKey;

    /**
     * 用户画像JSON，用于AI个性化回答
     */
    private String userTags;

    private LocalDateTime createTime;

    private Integer deleted;
}
