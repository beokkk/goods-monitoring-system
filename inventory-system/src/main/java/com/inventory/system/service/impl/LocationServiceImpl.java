package com.inventory.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.inventory.system.dto.LocationDTO;
import com.inventory.system.entity.Location;
import com.inventory.system.mapper.LocationMapper;
import com.inventory.system.service.LocationService;
import com.inventory.system.vo.LocationVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl extends ServiceImpl<LocationMapper, Location> implements LocationService {

    @Autowired
    private LocationMapper locationMapper;

    @Override
    public LocationVO addLocation(Long userId, LocationDTO locationDTO) {
        Location location = new Location();
        BeanUtils.copyProperties(locationDTO, location);
        location.setUserId(userId);
        this.save(location);
        return convertToVO(location);
    }

    @Override
    public LocationVO updateLocation(Long userId, LocationDTO locationDTO) {
        Location location = this.getById(locationDTO.getId());
        if (location == null || !location.getUserId().equals(userId)) {
            throw new RuntimeException("位置不存在或无权操作");
        }
        BeanUtils.copyProperties(locationDTO, location);
        this.updateById(location);
        return convertToVO(location);
    }

    @Override
    public void deleteLocation(Long userId, Long locationId) {
        Location location = this.getById(locationId);
        if (location == null || !location.getUserId().equals(userId)) {
            throw new RuntimeException("位置不存在或无权操作");
        }
        this.removeById(locationId);
    }

    @Override
    public List<LocationVO> getUserLocations(Long userId) {
        List<Location> list = this.list(new LambdaQueryWrapper<Location>()
                .eq(Location::getUserId, userId));
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public LocationVO getLocationDetail(Long userId, Long locationId) {
        Location location = this.getById(locationId);
        if (location == null || !location.getUserId().equals(userId)) {
            throw new RuntimeException("位置不存在或无权操作");
        }
        return convertToVO(location);
    }

    private LocationVO convertToVO(Location location) {
        LocationVO vo = new LocationVO();
        BeanUtils.copyProperties(location, vo);
        return vo;
    }
}
