package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.SysMenu;
import com.smartcampus.backend.mapper.SysMenuMapper;
import com.smartcampus.backend.service.ISysMenuService;
import org.springframework.stereotype.Service;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements ISysMenuService {
}
