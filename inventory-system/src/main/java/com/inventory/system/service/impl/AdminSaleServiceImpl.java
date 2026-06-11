package com.inventory.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.SaleQueryDTO;
import com.inventory.system.entity.SaleListing;
import com.inventory.system.entity.User;
import com.inventory.system.mapper.SaleListingMapper;
import com.inventory.system.mapper.UserMapper;
import com.inventory.system.service.AdminSaleService;
import com.inventory.system.vo.SaleListingVO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminSaleServiceImpl implements AdminSaleService {

    @Autowired
    private SaleListingMapper saleListingMapper;

    @Autowired
    private UserMapper userMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public PageResult<SaleListingVO> getPendingSales(SaleQueryDTO queryDTO) {
        Page<SaleListing> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<SaleListing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleListing::getDeleted, 0)
               .eq(SaleListing::getStatus, 0)
               .orderByAsc(SaleListing::getCreateTime);

        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
            wrapper.like(SaleListing::getTitle, queryDTO.getKeyword());
        }

        IPage<SaleListing> salePage = saleListingMapper.selectPage(page, wrapper);
        List<SaleListingVO> voList = salePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(salePage.getTotal(), salePage.getCurrent(), salePage.getSize(), voList);
    }

    @Override
    @Transactional
    public void auditSale(Long auditorId, Long saleId, Boolean approved, String remark) {
        SaleListing sale = saleListingMapper.selectById(saleId);
        if (sale == null || sale.getDeleted() == 1) {
            throw new RuntimeException("出售信息不存在");
        }
        if (sale.getStatus() != 0) {
            throw new RuntimeException("该出售信息已审核过");
        }

        sale.setStatus(approved ? 1 : 2);
        sale.setAuditRemark(remark);
        sale.setAuditorId(auditorId);
        sale.setAuditTime(LocalDateTime.now());
        saleListingMapper.updateById(sale);
    }

    @Override
    public PageResult<SaleListingVO> getAllSales(SaleQueryDTO queryDTO) {
        Page<SaleListing> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<SaleListing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleListing::getDeleted, 0)
               .orderByDesc(SaleListing::getCreateTime);

        if (queryDTO.getStatus() != null) {
            wrapper.eq(SaleListing::getStatus, queryDTO.getStatus());
        }

        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
            wrapper.like(SaleListing::getTitle, queryDTO.getKeyword());
        }

        if (queryDTO.getSellerId() != null) {
            wrapper.eq(SaleListing::getSellerId, queryDTO.getSellerId());
        }

        IPage<SaleListing> salePage = saleListingMapper.selectPage(page, wrapper);
        List<SaleListingVO> voList = salePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(salePage.getTotal(), salePage.getCurrent(), salePage.getSize(), voList);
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

        try {
            if (sale.getImages() != null) {
                vo.setImages(objectMapper.readValue(sale.getImages(), new TypeReference<List<String>>() {}));
            }
        } catch (Exception e) {
            vo.setImages(new ArrayList<>());
        }

        User seller = userMapper.selectById(sale.getSellerId());
        if (seller != null) {
            vo.setSellerName(seller.getNickname() != null ? seller.getNickname() : seller.getUsername());
        }

        return vo;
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
