package com.smartcampus.backend.controller;

import com.smartcampus.backend.common.Result;
import com.smartcampus.backend.entity.CampusAsset;
import com.smartcampus.backend.service.ICampusAssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campus/asset")
public class CampusAssetController {

    @Autowired
    private ICampusAssetService campusAssetService;

    @GetMapping("/list")
    public Result<List<CampusAsset>> list() {
        return Result.success(campusAssetService.list());
    }

    @PostMapping("/add")
    public Result<Boolean> add(@RequestBody CampusAsset asset) {
        return Result.success(campusAssetService.save(asset));
    }

    @PostMapping("/update")
    public Result<Boolean> update(@RequestBody CampusAsset asset) {
        return Result.success(campusAssetService.updateById(asset));
    }

    @PostMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(campusAssetService.removeById(id));
    }
}
