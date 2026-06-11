package com.inventory.system.controller;

import com.inventory.system.common.Result;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.SaleListingDTO;
import com.inventory.system.dto.SaleQueryDTO;
import com.inventory.system.service.SaleService;
import com.inventory.system.utils.SecurityUtils;
import com.inventory.system.vo.SaleListingVO;
import com.inventory.system.vo.TransactionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/sale")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @PostMapping("/publish")
    public Result<Long> publishSale(@RequestBody SaleListingDTO dto) {
        Long id = saleService.publishSale(SecurityUtils.getCurrentUserId(), dto);
        return Result.success(id);
    }

    @PutMapping("/{saleId}")
    public Result<Long> updateSale(@PathVariable Long saleId, @RequestBody SaleListingDTO dto) {
        Long id = saleService.updateSale(SecurityUtils.getCurrentUserId(), saleId, dto);
        return Result.success(id);
    }

    @GetMapping("/list")
    public Result<PageResult<SaleListingVO>> getSaleList(SaleQueryDTO queryDTO) {
        return Result.success(saleService.getSaleList(queryDTO));
    }

    @GetMapping("/{saleId}")
    public Result<SaleListingVO> getSaleDetail(@PathVariable Long saleId) {
        return Result.success(saleService.getSaleDetail(SecurityUtils.getCurrentUserId(), saleId));
    }

    @GetMapping("/my-posts")
    public Result<PageResult<SaleListingVO>> getMySales(SaleQueryDTO queryDTO) {
        queryDTO.setSellerId(SecurityUtils.getCurrentUserId());
        return Result.success(saleService.getMySales(SecurityUtils.getCurrentUserId(), queryDTO));
    }

    @PutMapping("/{saleId}/mark-sold")
    public Result<Void> markAsSold(@PathVariable Long saleId) {
        saleService.markAsSold(SecurityUtils.getCurrentUserId(), saleId);
        return Result.success();
    }

    @PutMapping("/{saleId}/off-shelf")
    public Result<Void> offShelf(@PathVariable Long saleId) {
        saleService.offShelf(SecurityUtils.getCurrentUserId(), saleId);
        return Result.success();
    }

    @PostMapping("/{saleId}/favorite")
    public Result<Void> toggleFavorite(@PathVariable Long saleId) {
        saleService.toggleFavorite(SecurityUtils.getCurrentUserId(), saleId);
        return Result.success();
    }

    @GetMapping("/my-favorites")
    public Result<PageResult<SaleListingVO>> getMyFavorites(SaleQueryDTO queryDTO) {
        return Result.success(saleService.getMyFavorites(SecurityUtils.getCurrentUserId(), queryDTO));
    }

    @GetMapping("/my-purchases")
    public Result<PageResult<TransactionVO>> getMyPurchases(SaleQueryDTO queryDTO) {
        return Result.success(saleService.getMyPurchases(SecurityUtils.getCurrentUserId(), queryDTO));
    }

    @GetMapping("/seller/{sellerId}")
    public Result<PageResult<SaleListingVO>> getSellerSales(
            @PathVariable Long sellerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        return Result.success(saleService.getSellerSales(sellerId, pageNum, pageSize));
    }

    @GetMapping("/seller/{sellerId}/history")
    public Result<PageResult<SaleListingVO>> getSellerHistory(
            @PathVariable Long sellerId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "12") Integer pageSize) {
        return Result.success(saleService.getSellerHistory(sellerId, pageNum, pageSize));
    }

    @GetMapping("/seller/orders")
    public Result<PageResult<TransactionVO>> getSellerOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(saleService.getSellerOrders(SecurityUtils.getCurrentUserId(), pageNum, pageSize));
    }

    @PostMapping("/pay")
    public Result<Void> payOrder(@RequestParam Long saleId, @RequestParam Integer quantity) {
        saleService.payOrder(SecurityUtils.getCurrentUserId(), saleId, quantity);
        return Result.success();
    }

    @PutMapping("/transaction/{transactionId}/ship")
    public Result<Void> shipOrder(@PathVariable Long transactionId) {
        saleService.shipOrder(SecurityUtils.getCurrentUserId(), transactionId);
        return Result.success();
    }

    @PutMapping("/transaction/{transactionId}/confirm")
    public Result<Void> confirmReceipt(@PathVariable Long transactionId) {
        saleService.confirmReceipt(SecurityUtils.getCurrentUserId(), transactionId);
        return Result.success();
    }

    @PutMapping("/transaction/{transactionId}/cancel")
    public Result<Void> cancelTransaction(@PathVariable Long transactionId) {
        saleService.cancelTransaction(SecurityUtils.getCurrentUserId(), transactionId);
        return Result.success();
    }

    @DeleteMapping("/{saleId}")
    public Result<Void> deleteSale(@PathVariable Long saleId) {
        saleService.deleteSale(SecurityUtils.getCurrentUserId(), saleId);
        return Result.success();
    }

    @PostMapping("/upload-image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        return Result.success("/uploads/sale-images/" + file.getOriginalFilename());
    }
}
