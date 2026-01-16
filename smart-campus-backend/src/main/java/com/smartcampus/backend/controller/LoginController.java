package com.smartcampus.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartcampus.backend.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class LoginController {

    private final com.smartcampus.backend.mapper.SysStudentMapper sysStudentMapper;
    private final com.smartcampus.backend.mapper.SysTeacherMapper sysTeacherMapper;
    private final com.smartcampus.backend.mapper.SysAdminMapper sysAdminMapper;

    @PostMapping("/login")
    public Result<com.smartcampus.backend.dto.LoginUserDTO> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        String role = loginData.get("role");

        if (role == null) {
            return Result.error("请选择登录角色");
        }

        com.smartcampus.backend.dto.LoginUserDTO loginUser = new com.smartcampus.backend.dto.LoginUserDTO();

        if ("student".equals(role)) {
            com.smartcampus.backend.entity.SysStudent student = sysStudentMapper.selectOne(
                    new LambdaQueryWrapper<com.smartcampus.backend.entity.SysStudent>()
                            .eq(com.smartcampus.backend.entity.SysStudent::getUsername, username));
            if (student == null || !student.getPassword().equals(password)) {
                return Result.error("账号或密码错误");
            }
            loginUser.setId(student.getId());
            loginUser.setUsername(student.getUsername());
            loginUser.setRealName(student.getRealName());
            loginUser.setRoleKey("student");
            loginUser.setStudentProfile(student);

        } else if ("teacher".equals(role)) {
            com.smartcampus.backend.entity.SysTeacher teacher = sysTeacherMapper.selectOne(
                    new LambdaQueryWrapper<com.smartcampus.backend.entity.SysTeacher>()
                            .eq(com.smartcampus.backend.entity.SysTeacher::getUsername, username));
            if (teacher == null || !teacher.getPassword().equals(password)) {
                return Result.error("账号或密码错误");
            }
            loginUser.setId(teacher.getId());
            loginUser.setUsername(teacher.getUsername());
            loginUser.setRealName(teacher.getRealName());
            loginUser.setRoleKey("teacher");
            loginUser.setTeacherProfile(teacher);

        } else if ("admin".equals(role)) {
            com.smartcampus.backend.entity.SysAdmin admin = sysAdminMapper.selectOne(
                    new LambdaQueryWrapper<com.smartcampus.backend.entity.SysAdmin>()
                            .eq(com.smartcampus.backend.entity.SysAdmin::getUsername, username));
            if (admin == null || !admin.getPassword().equals(password)) {
                return Result.error("账号或密码错误");
            }
            loginUser.setId(admin.getId());
            loginUser.setUsername(admin.getUsername());
            loginUser.setRealName(admin.getRealName());
            loginUser.setRoleKey("admin");
            loginUser.setAdminProfile(admin);
        } else {
            return Result.error("未知角色");
        }

        return Result.success(loginUser);
    }
}
