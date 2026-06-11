package com.inventory.system.service;

import com.inventory.system.common.PageResult;
import com.inventory.system.dto.SaleQueryDTO;
import com.inventory.system.vo.SaleListingVO;

public interface AdminSaleService {

    PageResult<SaleListingVO> getPendingSales(SaleQueryDTO queryDTO);

    void auditSale(Long auditorId, Long saleId, Boolean approved, String remark);

    PageResult<SaleListingVO> getAllSales(SaleQueryDTO queryDTO);
}
