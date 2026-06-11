package com.inventory.system.service;

import com.inventory.system.common.PageResult;
import com.inventory.system.dto.SaleListingDTO;
import com.inventory.system.dto.SaleQueryDTO;
import com.inventory.system.vo.SaleListingVO;
import com.inventory.system.vo.TransactionVO;

public interface SaleService {
    Long publishSale(Long userId, SaleListingDTO dto);
    Long updateSale(Long userId, Long saleId, SaleListingDTO dto);
    PageResult<SaleListingVO> getSaleList(SaleQueryDTO queryDTO);
    SaleListingVO getSaleDetail(Long userId, Long saleId);
    PageResult<SaleListingVO> getMySales(Long userId, SaleQueryDTO queryDTO);
    PageResult<TransactionVO> getMyPurchases(Long userId, SaleQueryDTO queryDTO);
    PageResult<TransactionVO> getSellerOrders(Long userId, Integer pageNum, Integer pageSize);

    void markAsSold(Long userId, Long saleId);
    void offShelf(Long userId, Long saleId);
    void toggleFavorite(Long userId, Long saleId);
    PageResult<SaleListingVO> getMyFavorites(Long userId, SaleQueryDTO queryDTO);

    void payOrder(Long buyerId, Long saleId, Integer quantity);
    void shipOrder(Long sellerId, Long transactionId);
    void confirmReceipt(Long buyerId, Long transactionId);
    void cancelTransaction(Long userId, Long transactionId);

    PageResult<SaleListingVO> getSellerHistory(Long sellerId, Integer pageNum, Integer pageSize);
    void deleteSale(Long userId, Long saleId);
    PageResult<SaleListingVO> getSellerSales(Long sellerId, Integer pageNum, Integer pageSize);
    void buyItem(Long userId, Long saleId, Integer quantity);
}
