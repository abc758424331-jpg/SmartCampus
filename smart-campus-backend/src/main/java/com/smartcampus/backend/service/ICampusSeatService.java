package com.smartcampus.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smartcampus.backend.entity.CampusSeat;

import java.util.List;

public interface ICampusSeatService extends IService<CampusSeat> {
    List<CampusSeat> listByAssetId(Long assetId);
}
