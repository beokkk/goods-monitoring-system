package com.inventory.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.SaleItemDTO;
import com.inventory.system.entity.Item;
import com.inventory.system.entity.SaleItem;
import com.inventory.system.entity.User;
import com.inventory.system.mapper.ItemMapper;
import com.inventory.system.mapper.SaleItemMapper;
import com.inventory.system.mapper.UserMapper;
import com.inventory.system.service.SaleItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SaleItemServiceImpl extends ServiceImpl<SaleItemMapper, SaleItem> implements SaleItemService {

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public SaleItem publishSale(Long userId, SaleItemDTO dto) {
        Item item = itemMapper.selectById(dto.getItemId());
        if (item == null || !item.getUserId().equals(userId)) {
            throw new RuntimeException("物品不存在或无权限");
        }

        SaleItem saleItem = new SaleItem();
        BeanUtils.copyProperties(dto, saleItem);
        saleItem.setSellerId(userId);
        saleItem.setStatus(1);
        saleItem.setPublishTime(LocalDateTime.now());
        save(saleItem);

        return getSaleDetail(saleItem.getId());
    }

    @Override
    @Transactional
    public SaleItem updateSale(Long userId, SaleItemDTO dto) {
        SaleItem saleItem = getById(dto.getId());
        if (saleItem == null || !saleItem.getSellerId().equals(userId)) {
            throw new RuntimeException("出售物品不存在或无权限");
        }

        BeanUtils.copyProperties(dto, saleItem, "itemId", "sellerId");
        updateById(saleItem);

        return getSaleDetail(saleItem.getId());
    }

    @Override
    @Transactional
    public void deleteSale(Long userId, Long id) {
        SaleItem saleItem = getById(id);
        if (saleItem == null || !saleItem.getSellerId().equals(userId)) {
            throw new RuntimeException("出售物品不存在或无权限");
        }
        removeById(id);
    }

    @Override
    public SaleItem getSaleDetail(Long id) {
        SaleItem saleItem = getById(id);
        if (saleItem == null) {
            throw new RuntimeException("出售物品不存在");
        }

        Item item = itemMapper.selectById(saleItem.getItemId());
        if (item != null) {
            saleItem.setItemName(item.getName());
        }

        User seller = userMapper.selectById(saleItem.getSellerId());
        if (seller != null) {
            saleItem.setSellerName(seller.getNickname());
            saleItem.setSellerAvatar(seller.getAvatar());
        }

        return saleItem;
    }

    @Override
    public PageResult<SaleItem> getMySales(Long userId, Integer page, Integer size, Integer status) {
        Page<SaleItem> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SaleItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleItem::getSellerId, userId)
                .eq(status != null, SaleItem::getStatus, status)
                .orderByDesc(SaleItem::getPublishTime);

        Page<SaleItem> result = page(pageParam, wrapper);
        fillSaleInfo(result.getRecords());

        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    public PageResult<SaleItem> getAllSales(Long userId, Integer page, Integer size, Integer status) {
        Page<SaleItem> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SaleItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(SaleItem::getSellerId, userId)
                .eq(status != null, SaleItem::getStatus, status)
                .eq(SaleItem::getStatus, 1)
                .orderByDesc(SaleItem::getPublishTime);

        Page<SaleItem> result = page(pageParam, wrapper);
        fillSaleInfo(result.getRecords());

        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    @Override
    @Transactional
    public void markAsSold(Long userId, Long id) {
        SaleItem saleItem = getById(id);
        if (saleItem == null) {
            throw new RuntimeException("出售物品不存在");
        }

        if (saleItem.getSellerId().equals(userId)) {
            saleItem.setStatus(2);
            saleItem.setSellTime(LocalDateTime.now());
            updateById(saleItem);
        } else if (saleItem.getSellerId().equals(userId)) {
            throw new RuntimeException("只能卖家确认售出");
        }
    }

    @Override
    @Transactional
    public void offlineSale(Long userId, Long id) {
        SaleItem saleItem = getById(id);
        if (saleItem == null || !saleItem.getSellerId().equals(userId)) {
            throw new RuntimeException("出售物品不存在或无权限");
        }
        saleItem.setStatus(3);
        updateById(saleItem);
    }

    private void fillSaleInfo(List<SaleItem> list) {
        for (SaleItem saleItem : list) {
            Item item = itemMapper.selectById(saleItem.getItemId());
            if (item != null) {
                saleItem.setItemName(item.getName());
            }

            User seller = userMapper.selectById(saleItem.getSellerId());
            if (seller != null) {
                saleItem.setSellerName(seller.getNickname());
                saleItem.setSellerAvatar(seller.getAvatar());
            }
        }
    }
}
