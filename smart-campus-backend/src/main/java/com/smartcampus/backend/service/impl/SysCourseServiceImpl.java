package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.SysCourse;
import com.smartcampus.backend.mapper.SysCourseMapper;
import com.smartcampus.backend.service.ISysCourseService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SysCourseServiceImpl extends ServiceImpl<SysCourseMapper, SysCourse> implements ISysCourseService {
    @Override
    public List<SysCourse> listByStudentId(Long studentId) {
        return this.list(new LambdaQueryWrapper<SysCourse>()
                .eq(SysCourse::getStudentId, studentId)
                .orderByAsc(SysCourse::getDayOfWeek)
                .orderByAsc(SysCourse::getPeriodStart));
    }
}
