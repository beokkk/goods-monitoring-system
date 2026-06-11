package com.inventory.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.inventory.system.dto.LocationDTO;
import com.inventory.system.entity.Location;
import com.inventory.system.vo.LocationVO;

import java.util.List;

public interface LocationService extends IService<Location> {

    // 1. 新增位置
    LocationVO addLocation(Long userId, LocationDTO locationDTO);

    // 2. 更新位置
    LocationVO updateLocation(Long userId, LocationDTO locationDTO);

    // 3. 删除位置
    void deleteLocation(Long userId, Long locationId);

    // 4. 获取当前用户的所有位置列表（接口里加上这个方法）
    List<LocationVO> getUserLocations(Long userId);

    // 5. 获取位置详情（接口里加上这个方法）
    LocationVO getLocationDetail(Long userId, Long locationId);
}
