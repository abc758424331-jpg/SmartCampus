package com.smartcampus.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smartcampus.backend.entity.CampusAsset;
import com.smartcampus.backend.mapper.CampusAssetMapper;
import com.smartcampus.backend.service.ICampusAssetService;
import org.springframework.stereotype.Service;

@Service
public class CampusAssetServiceImpl extends ServiceImpl<CampusAssetMapper, CampusAsset> implements ICampusAssetService {

    @org.springframework.beans.factory.annotation.Autowired
    private com.smartcampus.backend.mapper.CampusSeatMapper campusSeatMapper;

    @java.lang.Override
    public boolean removeById(java.io.Serializable id) {
        // 1. Delete associated seats
        campusSeatMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.smartcampus.backend.entity.CampusSeat>()
                        .eq(com.smartcampus.backend.entity.CampusSeat::getAssetId, id));

        // 2. Delete asset
        return super.removeById(id);
    }
}
