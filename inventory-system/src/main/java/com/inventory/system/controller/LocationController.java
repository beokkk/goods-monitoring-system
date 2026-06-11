package com.inventory.system.controller;

import com.inventory.system.common.Result;
import com.inventory.system.dto.LocationDTO;
import com.inventory.system.service.LocationService;
import com.inventory.system.utils.SecurityUtils;
import com.inventory.system.vo.LocationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class LocationController {

    @Autowired
    private LocationService locationService;

    @PostMapping("/location")
    public Result<LocationVO> addLocation(@RequestBody @Validated LocationDTO locationDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(locationService.addLocation(userId, locationDTO));
    }

    @PutMapping("/location/{id}")
    public Result<LocationVO> updateLocation(@PathVariable Long id, @RequestBody @Validated LocationDTO locationDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        locationDTO.setId(id);
        return Result.success(locationService.updateLocation(userId, locationDTO));
    }

    @DeleteMapping("/location/{id}")
    public Result<Void> deleteLocation(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        locationService.deleteLocation(userId, id);
        return Result.success();
    }

    @GetMapping("/locations")
    public Result<List<LocationVO>> getLocations() {
        Long userId = SecurityUtils.getCurrentUserId();
        // 确保 Service 层有这个方法
        return Result.success(locationService.getUserLocations(userId));
    }

    @GetMapping("/location/{id}")
    public Result<LocationVO> getLocationDetail(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(locationService.getLocationDetail(userId, id));
    }
}
