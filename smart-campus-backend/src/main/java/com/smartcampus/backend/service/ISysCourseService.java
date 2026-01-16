package com.smartcampus.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.backend.entity.SysCourse;
import java.util.List;

public interface ISysCourseService extends IService<SysCourse> {
    List<SysCourse> listByStudentId(Long studentId);
}
