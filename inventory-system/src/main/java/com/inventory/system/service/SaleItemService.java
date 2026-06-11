package com.inventory.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.SaleItemDTO;
import com.inventory.system.entity.SaleItem;

public interface SaleItemService extends IService<SaleItem> {

    SaleItem publishSale(Long userId, SaleItemDTO dto);

    SaleItem updateSale(Long userId, SaleItemDTO dto);

    void deleteSale(Long userId, Long id);

    SaleItem getSaleDetail(Long id);

    PageResult<SaleItem> getMySales(Long userId, Integer page, Integer size, Integer status);

    PageResult<SaleItem> getAllSales(Long userId, Integer page, Integer size, Integer status);

    void markAsSold(Long userId, Long id);

    void offlineSale(Long userId, Long id);
}
