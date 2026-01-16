package com.smartcampus.backend.dto;

import com.smartcampus.backend.entity.SysAdmin;
import com.smartcampus.backend.entity.SysStudent;
import com.smartcampus.backend.entity.SysTeacher;
import lombok.Data;

@Data
public class LoginUserDTO {
    // Common Fields from old SysUser
    private Long id;
    private String username;
    private String realName;
    private String avatar;
    private String roleKey;
    private String token; // For future usage

    // Specific Profiles
    private SysStudent studentProfile;
    private SysTeacher teacherProfile;
    private SysAdmin adminProfile;
}
