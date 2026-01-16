package com.smartcampus.backend.controller;

import com.smartcampus.backend.common.Result;
import com.smartcampus.backend.entity.CampusSeat;
import com.smartcampus.backend.service.ICampusSeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campus/seat")
public class CampusSeatController {

    @Autowired
    private ICampusSeatService campusSeatService;

    @GetMapping("/list/{assetId}")
    public Result<List<CampusSeat>> listByAsset(@PathVariable Long assetId) {
        return Result.success(campusSeatService.listByAssetId(assetId));
    }
}
