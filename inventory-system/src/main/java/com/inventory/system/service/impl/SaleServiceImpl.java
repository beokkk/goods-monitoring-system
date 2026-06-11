package com.inventory.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.SaleListingDTO;
import com.inventory.system.dto.SaleQueryDTO;
import com.inventory.system.entity.Item;
import com.inventory.system.entity.SaleFavorite;
import com.inventory.system.entity.SaleListing;
import com.inventory.system.entity.SaleTransaction;
import com.inventory.system.entity.User;
import com.inventory.system.mapper.ItemMapper;
import com.inventory.system.mapper.SaleFavoriteMapper;
import com.inventory.system.mapper.SaleListingMapper;
import com.inventory.system.mapper.SaleTransactionMapper;
import com.inventory.system.mapper.UserMapper;
import com.inventory.system.service.SaleService;
import com.inventory.system.vo.SaleListingVO;
import com.inventory.system.vo.TransactionVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SaleServiceImpl implements SaleService {

    @Autowired
    private SaleListingMapper saleListingMapper;
    @Autowired
    private SaleFavoriteMapper saleFavoriteMapper;
    @Autowired
    private SaleTransactionMapper saleTransactionMapper;
    @Autowired
    private ItemMapper itemMapper;
    @Autowired
    private UserMapper userMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    @Transactional
    public Long publishSale(Long userId, SaleListingDTO dto) {
        Item item = itemMapper.selectById(dto.getItemId());
        if (item == null || !item.getUserId().equals(userId)) throw new RuntimeException("物品不存在或无权限");
        if (item.getQuantity() < dto.getQuantity()) throw new RuntimeException("库存不足");

        SaleListing sale = new SaleListing();
        sale.setSellerId(userId);
        sale.setItemId(dto.getItemId());
        sale.setTitle(dto.getTitle());
        sale.setDescription(dto.getDescription());
        sale.setPrice(dto.getPrice());
        sale.setCondition(dto.getCondition());
        sale.setNegotiable(dto.getNegotiable() != null && dto.getNegotiable() ? 1 : 0);
        sale.setQuantity(dto.getQuantity());
        sale.setStatus(0);
        sale.setViewCount(0);
        sale.setFavoriteCount(0);

        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            try { sale.setImages(objectMapper.writeValueAsString(dto.getImages())); } catch (Exception e) { sale.setImages("[]"); }
        } else { sale.setImages("[]"); }

        saleListingMapper.insert(sale);
        return sale.getId();
    }

    @Override
    @Transactional
    public Long updateSale(Long userId, Long saleId, SaleListingDTO dto) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || sale.getDeleted() == 1) throw new RuntimeException("出售信息不存在");
        if (!sale.getSellerId().equals(userId)) throw new RuntimeException("无权限修改");
        if (sale.getStatus() != 1 && sale.getStatus() != 2) throw new RuntimeException("只有审核通过或拒绝的商品可编辑");

        Item item = itemMapper.selectById(dto.getItemId());
        if (item == null || !item.getUserId().equals(userId)) throw new RuntimeException("物品不存在或无权限");
        if (item.getQuantity() < dto.getQuantity()) throw new RuntimeException("库存不足");

        sale.setItemId(dto.getItemId());
        sale.setTitle(dto.getTitle());
        sale.setDescription(dto.getDescription());
        sale.setPrice(dto.getPrice());
        sale.setCondition(dto.getCondition());
        sale.setNegotiable(dto.getNegotiable() != null && dto.getNegotiable() ? 1 : 0);
        sale.setQuantity(dto.getQuantity());
        sale.setStatus(0);
        sale.setAuditRemark(null);
        sale.setAuditorId(null);
        sale.setAuditTime(null);

        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            try { sale.setImages(objectMapper.writeValueAsString(dto.getImages())); } catch (Exception e) { sale.setImages("[]"); }
        } else { sale.setImages("[]"); }

        saleListingMapper.updateById(sale);
        return sale.getId();
    }

    @Override
    public PageResult<SaleListingVO> getSaleList(SaleQueryDTO queryDTO) {
        Page<SaleListing> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<SaleListing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleListing::getStatus, 1).eq(SaleListing::getDeleted, 0);

        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) wrapper.like(SaleListing::getTitle, queryDTO.getKeyword());
        if (queryDTO.getCategoryId() != null) wrapper.eq(SaleListing::getItemId, queryDTO.getCategoryId());
        if (queryDTO.getMinPrice() != null) wrapper.ge(SaleListing::getPrice, queryDTO.getMinPrice());
        if (queryDTO.getMaxPrice() != null) wrapper.le(SaleListing::getPrice, queryDTO.getMaxPrice());
        if (queryDTO.getCondition() != null && !queryDTO.getCondition().isEmpty()) wrapper.eq(SaleListing::getCondition, queryDTO.getCondition());

        applySorting(wrapper, queryDTO.getSortField(), queryDTO.getSortOrder());

        IPage<SaleListing> salePage = saleListingMapper.selectPage(page, wrapper);
        List<SaleListingVO> voList = salePage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return new PageResult<>(salePage.getTotal(), queryDTO.getPageNum().longValue(), queryDTO.getPageSize().longValue(), voList);
    }

    @Override
    public PageResult<SaleListingVO> getSellerSales(Long sellerId, Integer pageNum, Integer pageSize) {
        Page<SaleListing> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SaleListing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleListing::getSellerId, sellerId).eq(SaleListing::getStatus, 1).eq(SaleListing::getDeleted, 0).orderByDesc(SaleListing::getCreateTime);
        IPage<SaleListing> salePage = saleListingMapper.selectPage(page, wrapper);
        List<SaleListingVO> voList = salePage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return new PageResult<>(salePage.getTotal(), pageNum.longValue(), pageSize.longValue(), voList);
    }

    @Override
    public SaleListingVO getSaleDetail(Long userId, Long saleId) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || sale.getDeleted() == 1) throw new RuntimeException("出售信息不存在");
        sale.setViewCount(sale.getViewCount() + 1);
        saleListingMapper.updateById(sale);
        SaleListingVO vo = convertToVO(sale);
        if (userId != null) {
            Long count = saleFavoriteMapper.selectCount(new LambdaQueryWrapper<SaleFavorite>().eq(SaleFavorite::getUserId, userId).eq(SaleFavorite::getSaleId, saleId));
            vo.setIsFavorite(count > 0);
        }
        return vo;
    }

    @Override
    public PageResult<SaleListingVO> getMySales(Long userId, SaleQueryDTO queryDTO) {
        Page<SaleListing> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<SaleListing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleListing::getSellerId, userId).eq(SaleListing::getDeleted, 0);
        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) wrapper.like(SaleListing::getTitle, queryDTO.getKeyword());
        if (queryDTO.getStatus() != null) wrapper.eq(SaleListing::getStatus, queryDTO.getStatus());
        applySorting(wrapper, queryDTO.getSortField(), queryDTO.getSortOrder());
        IPage<SaleListing> salePage = saleListingMapper.selectPage(page, wrapper);
        List<SaleListingVO> voList = salePage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return new PageResult<>(salePage.getTotal(), queryDTO.getPageNum().longValue(), queryDTO.getPageSize().longValue(), voList);
    }

    @Override
    public PageResult<TransactionVO> getMyPurchases(Long userId, SaleQueryDTO queryDTO) {
        Page<SaleTransaction> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<SaleTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleTransaction::getBuyerId, userId);
        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) wrapper.like(SaleTransaction::getSaleTitle, queryDTO.getKeyword());
        applyTransactionSorting(wrapper, queryDTO.getSortField(), queryDTO.getSortOrder());
        IPage<SaleTransaction> transactionPage = saleTransactionMapper.selectPage(page, wrapper);
        List<TransactionVO> voList = transactionPage.getRecords().stream().map(this::convertTransactionToVO).collect(Collectors.toList());
        return new PageResult<>(transactionPage.getTotal(), queryDTO.getPageNum().longValue(), queryDTO.getPageSize().longValue(), voList);
    }

    @Override
    @Transactional
    public void payOrder(Long buyerId, Long saleId, Integer quantity) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || sale.getDeleted() == 1) throw new RuntimeException("商品不存在");
        if (sale.getStatus() != 1) throw new RuntimeException("商品不可购买");
        if (sale.getQuantity() < quantity) throw new RuntimeException("库存不足");
        if (sale.getSellerId().equals(buyerId)) throw new RuntimeException("不能购买自己的商品");

        SaleTransaction transaction = new SaleTransaction();
        transaction.setBuyerId(buyerId);
        transaction.setSellerId(sale.getSellerId());
        transaction.setSaleId(saleId);
        transaction.setItemId(sale.getItemId());
        transaction.setSaleTitle(sale.getTitle());
        transaction.setPrice(sale.getPrice());
        transaction.setQuantity(quantity);
        transaction.setStatus(1);
        saleTransactionMapper.insert(transaction);

        sale.setQuantity(sale.getQuantity() - quantity);
        if (sale.getQuantity() == 0) sale.setStatus(3);
        saleListingMapper.updateById(sale);
    }

    @Override
    @Transactional
    public void shipOrder(Long sellerId, Long transactionId) {
        SaleTransaction transaction = saleTransactionMapper.selectById(transactionId);
        if (transaction == null || !transaction.getSellerId().equals(sellerId)) throw new RuntimeException("订单不存在或无权限");
        if (transaction.getStatus() != 1) throw new RuntimeException("订单状态不正确");
        transaction.setStatus(2);
        saleTransactionMapper.updateById(transaction);
    }

    @Override
    @Transactional
    public void confirmReceipt(Long buyerId, Long transactionId) {
        SaleTransaction transaction = saleTransactionMapper.selectById(transactionId);
        if (transaction == null || !transaction.getBuyerId().equals(buyerId)) throw new RuntimeException("订单不存在或无权限");
        if (transaction.getStatus() != 2) throw new RuntimeException("订单未发货");
        transaction.setStatus(3);
        saleTransactionMapper.updateById(transaction);
    }

    @Override
    @Transactional
    public void cancelTransaction(Long userId, Long transactionId) {
        SaleTransaction transaction = saleTransactionMapper.selectById(transactionId);
        if (transaction == null) throw new RuntimeException("订单不存在");
        if (!transaction.getBuyerId().equals(userId) && !transaction.getSellerId().equals(userId)) throw new RuntimeException("无权限");
        if (transaction.getStatus() >= 3) throw new RuntimeException("当前订单状态无法取消");

        SaleListing sale = saleListingMapper.selectById(transaction.getSaleId());
        if (sale != null) {
            sale.setQuantity(sale.getQuantity() + transaction.getQuantity());
            if (sale.getStatus() == 3 && sale.getQuantity() > 0) sale.setStatus(1);
            saleListingMapper.updateById(sale);
        }
        transaction.setStatus(4);
        transaction.setCancelType(0); // 0-手动取消
        saleTransactionMapper.updateById(transaction);
    }

    @Override
    public PageResult<SaleListingVO> getSellerHistory(Long sellerId, Integer pageNum, Integer pageSize) {
        Page<SaleListing> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SaleListing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleListing::getSellerId, sellerId).in(SaleListing::getStatus, 3, 4).eq(SaleListing::getDeleted, 0).orderByDesc(SaleListing::getCreateTime);
        IPage<SaleListing> resultPage = saleListingMapper.selectPage(page, wrapper);
        List<SaleListingVO> voList = resultPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return new PageResult<>(resultPage.getTotal(), pageNum.longValue(), pageSize.longValue(), voList);
    }

    @Override
    @Transactional
    public void deleteSale(Long userId, Long saleId) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || !sale.getSellerId().equals(userId)) throw new RuntimeException("商品不存在或无权限");
        sale.setDeleted(1);
        saleListingMapper.updateById(sale);
    }

    @Override
    public PageResult<TransactionVO> getSellerOrders(Long userId, Integer pageNum, Integer pageSize) {
        Page<SaleTransaction> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SaleTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleTransaction::getSellerId, userId).orderByDesc(SaleTransaction::getCreateTime);
        IPage<SaleTransaction> transactionPage = saleTransactionMapper.selectPage(page, wrapper);
        List<TransactionVO> voList = transactionPage.getRecords().stream().map(this::convertTransactionToVO).collect(Collectors.toList());
        return new PageResult<>(transactionPage.getTotal(), pageNum.longValue(), pageSize.longValue(), voList);
    }

    @Override
    @Transactional
    public void markAsSold(Long userId, Long saleId) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || !sale.getSellerId().equals(userId)) throw new RuntimeException("出售信息不存在或无权限");
        if (sale.getStatus() != 1) throw new RuntimeException("只有审核通过的出售才能标记为已售出");
        sale.setStatus(3);
        saleListingMapper.updateById(sale);
        Item item = itemMapper.selectById(sale.getItemId());
        if (item != null) {
            item.setQuantity(item.getQuantity() - sale.getQuantity());
            if (item.getQuantity() <= 0) item.setStatus(3);
            itemMapper.updateById(item);
        }
    }

    @Override
    @Transactional
    public void offShelf(Long userId, Long saleId) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || !sale.getSellerId().equals(userId)) throw new RuntimeException("出售信息不存在或无权限");
        sale.setStatus(4);
        saleListingMapper.updateById(sale);
    }

    @Override
    @Transactional
    public void toggleFavorite(Long userId, Long saleId) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || sale.getDeleted() == 1) throw new RuntimeException("出售信息不存在");
        SaleFavorite exist = saleFavoriteMapper.selectOne(new LambdaQueryWrapper<SaleFavorite>().eq(SaleFavorite::getUserId, userId).eq(SaleFavorite::getSaleId, saleId));
        if (exist != null) {
            saleFavoriteMapper.deleteById(exist.getId());
            sale.setFavoriteCount(Math.max(0, sale.getFavoriteCount() - 1));
        } else {
            SaleFavorite favorite = new SaleFavorite();
            favorite.setUserId(userId);
            favorite.setSaleId(saleId);
            saleFavoriteMapper.insert(favorite);
            sale.setFavoriteCount(sale.getFavoriteCount() + 1);
        }
        saleListingMapper.updateById(sale);
    }

    @Override
    public PageResult<SaleListingVO> getMyFavorites(Long userId, SaleQueryDTO queryDTO) {
        Page<SaleFavorite> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<SaleFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleFavorite::getUserId, userId);
        IPage<SaleFavorite> favPage = saleFavoriteMapper.selectPage(page, wrapper);
        List<Long> saleIds = favPage.getRecords().stream().map(SaleFavorite::getSaleId).collect(Collectors.toList());
        if (saleIds.isEmpty()) return new PageResult<>(0L, queryDTO.getPageNum().longValue(), queryDTO.getPageSize().longValue(), new ArrayList<>());
        Page<SaleListing> salePage = new Page<>(1, saleIds.size());
        LambdaQueryWrapper<SaleListing> saleWrapper = new LambdaQueryWrapper<>();
        saleWrapper.in(SaleListing::getId, saleIds).eq(SaleListing::getDeleted, 0);
        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) saleWrapper.like(SaleListing::getTitle, queryDTO.getKeyword());
        applySorting(saleWrapper, queryDTO.getSortField(), queryDTO.getSortOrder());
        IPage<SaleListing> resultPage = saleListingMapper.selectPage(salePage, saleWrapper);
        List<SaleListingVO> voList = resultPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return new PageResult<>(favPage.getTotal(), queryDTO.getPageNum().longValue(), queryDTO.getPageSize().longValue(), voList);
    }

    @Override
    @Transactional
    public void buyItem(Long userId, Long saleId, Integer quantity) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || sale.getDeleted() == 1) throw new RuntimeException("出售信息不存在");
        if (sale.getStatus() != 1) throw new RuntimeException("该商品当前不可购买");
        if (sale.getQuantity() < quantity) throw new RuntimeException("库存不足");
        if (sale.getSellerId().equals(userId)) throw new RuntimeException("不能购买自己发布的商品");

        SaleTransaction transaction = new SaleTransaction();
        transaction.setBuyerId(userId);
        transaction.setSellerId(sale.getSellerId());
        transaction.setSaleId(saleId);
        transaction.setItemId(sale.getItemId());
        transaction.setSaleTitle(sale.getTitle());
        transaction.setPrice(sale.getPrice());
        transaction.setQuantity(quantity);
        transaction.setStatus(0);
        saleTransactionMapper.insert(transaction);

        if (sale.getQuantity().equals(quantity)) sale.setStatus(3);
        else sale.setQuantity(sale.getQuantity() - quantity);
        saleListingMapper.updateById(sale);
    }

    private void applySorting(LambdaQueryWrapper<SaleListing> wrapper, String sortField, String sortOrder) {
        boolean isAsc = sortOrder == null || "asc".equalsIgnoreCase(sortOrder);
        if ("price".equals(sortField)) wrapper.orderBy(true, isAsc, SaleListing::getPrice);
        else wrapper.orderBy(true, isAsc, SaleListing::getCreateTime);
    }

    private void applyTransactionSorting(LambdaQueryWrapper<SaleTransaction> wrapper, String sortField, String sortOrder) {
        boolean isAsc = sortOrder == null || "asc".equalsIgnoreCase(sortOrder);
        if ("price".equals(sortField)) wrapper.orderBy(true, isAsc, SaleTransaction::getPrice);
        else wrapper.orderBy(true, isAsc, SaleTransaction::getCreateTime);
    }

    private SaleListingVO convertToVO(SaleListing sale) {
        SaleListingVO vo = new SaleListingVO();
        vo.setId(sale.getId());
        vo.setSellerId(sale.getSellerId());
        vo.setItemId(sale.getItemId());
        vo.setTitle(sale.getTitle());
        vo.setDescription(sale.getDescription());
        vo.setPrice(sale.getPrice());
        vo.setCondition(sale.getCondition());
        vo.setNegotiable(sale.getNegotiable() != null && sale.getNegotiable() == 1);
        vo.setStatus(sale.getStatus());
        vo.setStatusText(getStatusText(sale.getStatus()));
        vo.setAuditRemark(sale.getAuditRemark());
        vo.setAuditorId(sale.getAuditorId());
        vo.setAuditTime(sale.getAuditTime());
        vo.setQuantity(sale.getQuantity());
        vo.setViewCount(sale.getViewCount());
        vo.setFavoriteCount(sale.getFavoriteCount());
        vo.setCreateTime(sale.getCreateTime());
        try { if (sale.getImages() != null) vo.setImages(objectMapper.readValue(sale.getImages(), new TypeReference<List<String>>() {})); } catch (Exception e) { vo.setImages(new ArrayList<>()); }
        User seller = userMapper.selectById(sale.getSellerId());
        if (seller != null) vo.setSellerName(seller.getNickname() != null ? seller.getNickname() : seller.getUsername());
        Item item = itemMapper.selectById(sale.getItemId());
        if (item != null) vo.setItemName(item.getName());
        return vo;
    }

    private TransactionVO convertTransactionToVO(SaleTransaction transaction) {
        TransactionVO vo = new TransactionVO();
        vo.setId(transaction.getId());
        vo.setBuyerId(transaction.getBuyerId());
        vo.setSellerId(transaction.getSellerId());
        vo.setSaleId(transaction.getSaleId());
        vo.setItemId(transaction.getItemId());
        vo.setPrice(transaction.getPrice());
        vo.setQuantity(transaction.getQuantity());
        vo.setStatus(transaction.getStatus());
        vo.setCancelType(transaction.getCancelType());
        vo.setStatusText(getTransactionStatusText(transaction.getStatus()));
        vo.setCreateTime(transaction.getCreateTime());
        vo.setSaleTitle(transaction.getSaleTitle());
        User buyer = userMapper.selectById(transaction.getBuyerId());
        if (buyer != null) vo.setBuyerName(buyer.getNickname() != null ? buyer.getNickname() : buyer.getUsername());
        User seller = userMapper.selectById(transaction.getSellerId());
        if (seller != null) vo.setSellerName(seller.getNickname() != null ? seller.getNickname() : seller.getUsername());
        Item item = itemMapper.selectById(transaction.getItemId());
        if (item != null) vo.setItemName(item.getName());
        return vo;
    }

    private String getTransactionStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待支付";
            case 1: return "待发货";
            case 2: return "已发货";
            case 3: return "交易完成";
            case 4: return "已取消";
            default: return "未知";
        }
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "待审核";
            case 1: return "审核通过";
            case 2: return "审核拒绝";
            case 3: return "已售出";
            case 4: return "已下架";
            default: return "未知";
        }
    }
}
