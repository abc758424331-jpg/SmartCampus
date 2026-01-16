package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.CampusSeat;
import com.smartcampus.backend.mapper.CampusSeatMapper;
import com.smartcampus.backend.service.ICampusSeatService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CampusSeatServiceImpl extends ServiceImpl<CampusSeatMapper, CampusSeat> implements ICampusSeatService {
    @Override
    public List<CampusSeat> listByAssetId(Long assetId) {
        return this.list(new LambdaQueryWrapper<CampusSeat>()
                .eq(CampusSeat::getAssetId, assetId)
                .orderByAsc(CampusSeat::getSeatNumber));
    }
}
