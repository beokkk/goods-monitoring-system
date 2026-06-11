package com.inventory.system.controller;

import com.inventory.system.common.PageResult;
import com.inventory.system.common.Result;
import com.inventory.system.dto.SaleQueryDTO;
import com.inventory.system.service.AdminSaleService;
import com.inventory.system.utils.SecurityUtils;
import com.inventory.system.vo.SaleListingVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/sale")
public class AdminSaleController {

    @Autowired
    private AdminSaleService adminSaleService;

    @GetMapping("/pending")
    public Result<PageResult<SaleListingVO>> getPendingSales(SaleQueryDTO queryDTO) {
        PageResult<SaleListingVO> result = adminSaleService.getPendingSales(queryDTO);
        return Result.success(result);
    }

    @PutMapping("/{id}/audit")
    public Result<Void> auditSale(
            @PathVariable Long id,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String remark) {
        Long auditorId = SecurityUtils.getCurrentUserId();
        adminSaleService.auditSale(auditorId, id, approved, remark);
        return Result.success(null);
    }

    @GetMapping("/all")
    public Result<PageResult<SaleListingVO>> getAllSales(SaleQueryDTO queryDTO) {
        PageResult<SaleListingVO> result = adminSaleService.getAllSales(queryDTO);
        return Result.success(result);
    }
}
