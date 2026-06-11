package com.inventory.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.inventory.system.common.PageResult;
import com.inventory.system.dto.ConsumeDTO;
import com.inventory.system.dto.ItemDTO;
import com.inventory.system.dto.ItemQueryDTO;
import com.inventory.system.entity.Category;
import com.inventory.system.entity.Item;
import com.inventory.system.entity.Location;
import com.inventory.system.entity.SaleListing;
import com.inventory.system.mapper.CategoryMapper;
import com.inventory.system.mapper.ItemMapper;
import com.inventory.system.mapper.LocationMapper;
import com.inventory.system.mapper.SaleListingMapper;
import com.inventory.system.service.ItemService;
import com.inventory.system.vo.ItemVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemServiceImpl extends ServiceImpl<ItemMapper, Item> implements ItemService {

    @Autowired
    private ItemMapper itemMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private LocationMapper locationMapper;
    @Autowired
    private SaleListingMapper saleListingMapper;

    @Override
    public ItemVO addItem(Long userId, ItemDTO itemDTO) {
        Item item = new Item();

        item.setUserId(userId);
        item.setName(itemDTO.getName());
        item.setBrand(itemDTO.getBrand());
        item.setPrice(itemDTO.getPrice() != null ? itemDTO.getPrice() : BigDecimal.ZERO);
        item.setQuantity(itemDTO.getQuantity() != null ? itemDTO.getQuantity() : 1);
        item.setUnit(itemDTO.getUnit() != null ? itemDTO.getUnit() : "个");
        item.setNotes(itemDTO.getRemark());
        item.setRemindDays(itemDTO.getRemindDays() != null ? itemDTO.getRemindDays() : 7);
        item.setStatus(0);

        if (itemDTO.getExpiryDate() != null && !itemDTO.getExpiryDate().trim().isEmpty()) {
            try {
                String cleanDate = itemDTO.getExpiryDate().trim();
                if (cleanDate.contains("T")) cleanDate = cleanDate.split("T")[0];

                System.out.println("[addItem] 接收到前端日期: " + cleanDate);

                item.setExpiryDate(LocalDate.parse(cleanDate, DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (Exception e) {
                System.out.println("[ERROR] 日期解析失败: " + itemDTO.getExpiryDate());
                throw new RuntimeException("日期格式错误，请使用 yyyy-MM-dd 格式");
            }
        } else {
            throw new RuntimeException("保质期日期不能为空");
        }

        item.setCategoryId(parseIdOrName(itemDTO.getCategoryId(), "category", userId));
        item.setLocationId(parseIdOrName(itemDTO.getLocationId(), "location", userId));

        this.save(item);
        return convertToVO(item);
    }

    @Override
    public ItemVO updateItem(Long userId, ItemDTO itemDTO) {
        Item item = this.getById(itemDTO.getId());
        if (item == null || !item.getUserId().equals(userId)) {
            throw new RuntimeException("物品不存在或无权操作");
        }

        item.setName(itemDTO.getName());
        item.setBrand(itemDTO.getBrand());
        item.setPrice(itemDTO.getPrice() != null ? itemDTO.getPrice() : BigDecimal.ZERO);
        item.setQuantity(itemDTO.getQuantity() != null ? itemDTO.getQuantity() : 1);
        item.setUnit(itemDTO.getUnit() != null ? itemDTO.getUnit() : "个");
        item.setNotes(itemDTO.getRemark());
        item.setRemindDays(itemDTO.getRemindDays() != null ? itemDTO.getRemindDays() : 7);

        if (itemDTO.getExpiryDate() != null && !itemDTO.getExpiryDate().trim().isEmpty()) {
            try {
                String cleanDate = itemDTO.getExpiryDate().trim();
                if (cleanDate.contains("T")) cleanDate = cleanDate.split("T")[0];
                System.out.println("[updateItem] 接收到前端日期: " + cleanDate);
                item.setExpiryDate(LocalDate.parse(cleanDate, DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (Exception e) {
                System.out.println("[ERROR] 更新日期解析失败: " + itemDTO.getExpiryDate());
                throw new RuntimeException("日期格式错误，请使用 yyyy-MM-dd 格式");
            }
        }

        item.setCategoryId(parseIdOrName(itemDTO.getCategoryId(), "category", userId));
        item.setLocationId(parseIdOrName(itemDTO.getLocationId(), "location", userId));

        item.setUpdateTime(null);

        this.updateById(item);
        return convertToVO(item);
    }

    private Long parseIdOrName(String value, String type, Long userId) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            if ("category".equals(type)) return getOrCreateCategory(userId, value.trim());
            if ("location".equals(type)) return getOrCreateLocation(userId, value.trim());
        }
        return null;
    }

    private Long getOrCreateCategory(Long userId, String name) {
        Category cat = categoryMapper.selectOne(new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name)
                .eq(Category::getUserId, userId));
        if (cat != null) return cat.getId();
        Category newCat = new Category();
        newCat.setUserId(userId);
        newCat.setName(name);
        categoryMapper.insert(newCat);
        return newCat.getId();
    }

    private Long getOrCreateLocation(Long userId, String name) {
        Location loc = locationMapper.selectOne(new LambdaQueryWrapper<Location>()
                .eq(Location::getName, name)
                .eq(Location::getUserId, userId));
        if (loc != null) return loc.getId();
        Location newLoc = new Location();
        newLoc.setUserId(userId);
        newLoc.setName(name);
        locationMapper.insert(newLoc);
        return newLoc.getId();
    }

    @Override
    public void deleteItem(Long userId, Long itemId) {
        Item item = this.getById(itemId);
        if (item == null || !item.getUserId().equals(userId)) throw new RuntimeException("物品不存在");
        this.removeById(itemId);
    }

    @Override
    public ItemVO getItemDetail(Long userId, Long itemId) {
        Item item = this.getById(itemId);
        if (item == null || !item.getUserId().equals(userId)) throw new RuntimeException("物品不存在");
        ItemVO vo = convertToVO(item);

        // 统计库存分布
        calculateInventoryDistribution(item, vo);

        return vo;
    }

    @Override
    public PageResult<ItemVO> getItemList(Long userId, ItemQueryDTO queryDTO) {
        Page<Item> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        LambdaQueryWrapper<Item> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Item::getUserId, userId).eq(Item::getDeleted, 0);

        if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isEmpty()) {
            wrapper.like(Item::getName, queryDTO.getKeyword()).or().like(Item::getBrand, queryDTO.getKeyword());
        }
        if (queryDTO.getCategoryId() != null) wrapper.eq(Item::getCategoryId, queryDTO.getCategoryId());
        if (queryDTO.getLocationId() != null) wrapper.eq(Item::getLocationId, queryDTO.getLocationId());

        // 根据 status 动态筛选
        if (queryDTO.getStatus() != null) {
            LocalDate now = LocalDate.now();
            switch (queryDTO.getStatus()) {
                case 0: // 正常：未过期且超过提醒天数
                    wrapper.gt(Item::getExpiryDate, now.plusDays(30));
                    break;
                case 1: // 即将过期：0-30 天内
                    wrapper.le(Item::getExpiryDate, now.plusDays(30))
                            .ge(Item::getExpiryDate, now);
                    break;
                case 2: // 已过期
                    wrapper.lt(Item::getExpiryDate, now);
                    break;
                case 3: // 在售中（根据业务逻辑调整）
                    wrapper.eq(Item::getStatus, 3);
                    break;
                case 4: // 已售出（根据业务逻辑调整）
                    wrapper.eq(Item::getStatus, 4);
                    break;
            }
        }

        wrapper.orderByDesc(Item::getCreateTime);
        IPage<Item> itemPage = this.page(page, wrapper);
        List<ItemVO> voList = itemPage.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return new PageResult<>(itemPage.getTotal(), itemPage.getCurrent(), itemPage.getSize(), voList);
    }


    @Override
    public void consumeItem(Long userId, ConsumeDTO consumeDTO) {
        Item item = this.getById(consumeDTO.getItemId());
        if (item == null || !item.getUserId().equals(userId)) throw new RuntimeException("物品不存在");
        if (item.getQuantity() < consumeDTO.getQuantity()) throw new RuntimeException("库存不足");
        item.setQuantity(item.getQuantity() - consumeDTO.getQuantity());
        if (item.getQuantity() == 0) item.setStatus(3);
        this.updateById(item);
    }

    @Override
    public void markAsUsedUp(Long userId, Long itemId) {
        Item item = this.getById(itemId);
        if (item == null || !item.getUserId().equals(userId)) throw new RuntimeException("物品不存在");
        item.setQuantity(0); item.setStatus(3);
        this.updateById(item);
    }

    @Override
    public void discardItem(Long userId, Long itemId) {
        Item item = this.getById(itemId);
        if (item == null || !item.getUserId().equals(userId)) throw new RuntimeException("物品不存在");
        item.setQuantity(0); item.setStatus(4);
        this.updateById(item);
    }

    @Override
    public List<ItemVO> getExpiringItems(Long userId) {
        return this.list(new LambdaQueryWrapper<Item>().eq(Item::getUserId, userId)).stream().map(this::convertToVO).filter(vo -> vo.getStatus() == 1).collect(Collectors.toList());
    }

    @Override
    public List<ItemVO> getExpiredItems(Long userId) {
        return this.list(new LambdaQueryWrapper<Item>().eq(Item::getUserId, userId)).stream().map(this::convertToVO).filter(vo -> vo.getStatus() == 2).collect(Collectors.toList());
    }

    /**
     * 统计物品的库存分布
     */
    private void calculateInventoryDistribution(Item item, ItemVO vo) {
        Long itemId = item.getId();

        // 待审核数量（status = 0）
        LambdaQueryWrapper<SaleListing> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(SaleListing::getItemId, itemId)
                .eq(SaleListing::getStatus, 0)
                .eq(SaleListing::getDeleted, 0);
        List<SaleListing> pendingList = saleListingMapper.selectList(pendingWrapper);
        int pendingQuantity = pendingList.stream().mapToInt(SaleListing::getQuantity).sum();

        // 出售中数量（status = 1）
        LambdaQueryWrapper<SaleListing> sellingWrapper = new LambdaQueryWrapper<>();
        sellingWrapper.eq(SaleListing::getItemId, itemId)
                .eq(SaleListing::getStatus, 1)
                .eq(SaleListing::getDeleted, 0);
        List<SaleListing> sellingList = saleListingMapper.selectList(sellingWrapper);
        int sellingQuantity = sellingList.stream().mapToInt(SaleListing::getQuantity).sum();

        // 已售出数量（status = 3）
        LambdaQueryWrapper<SaleListing> soldWrapper = new LambdaQueryWrapper<>();
        soldWrapper.eq(SaleListing::getItemId, itemId)
                .eq(SaleListing::getStatus, 3)
                .eq(SaleListing::getDeleted, 0);
        List<SaleListing> soldList = saleListingMapper.selectList(soldWrapper);
        int soldQuantity = soldList.stream().mapToInt(SaleListing::getQuantity).sum();

        // 可用数量 = 总数量 - 待审核 - 出售中 - 已售出
        int totalQuantity = item.getQuantity() != null ? item.getQuantity() : 0;
        int availableQuantity = Math.max(0, totalQuantity - pendingQuantity - sellingQuantity - soldQuantity);

        vo.setAvailableQuantity(availableQuantity);
        vo.setPendingQuantity(pendingQuantity);
        vo.setSellingQuantity(sellingQuantity);
        vo.setSoldQuantity(soldQuantity);
    }

    private ItemVO convertToVO(Item item) {
        ItemVO vo = new ItemVO();

        vo.setId(item.getId());
        vo.setName(item.getName());
        vo.setCategoryId(item.getCategoryId());
        vo.setLocationId(item.getLocationId());
        vo.setQuantity(item.getQuantity());
        vo.setUnit(item.getUnit());
        vo.setExpiryDate(item.getExpiryDate());
        vo.setRemindDays(item.getRemindDays());
        vo.setStatus(item.getStatus());
        vo.setPurchaseDate(item.getPurchaseDate());
        vo.setPrice(item.getPrice());
        vo.setBrand(item.getBrand());
        vo.setSpecification(item.getSpecification());
        vo.setNotes(item.getNotes());
        vo.setImageUrl(item.getImageUrl());
        vo.setCreateTime(item.getCreateTime());
        vo.setUpdateTime(item.getUpdateTime());

        if (item.getCategoryId() != null) {
            Category category = categoryMapper.selectById(item.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        if (item.getLocationId() != null) {
            Location location = locationMapper.selectById(item.getLocationId());
            if (location != null) {
                vo.setLocationName(location.getName());
            }
        }

        vo.setStatus(calculateStatus(item));
        vo.setStatusText(getStatusText(vo.getStatus()));
        vo.setDaysRemaining(calculateDaysRemaining(item));

        return vo;
    }

    private int calculateStatus(Item item) {
        if (item.getQuantity() == 0) return 3;
        if (item.getExpiryDate() == null) return 0;
        LocalDate now = LocalDate.now();
        long days = ChronoUnit.DAYS.between(now, item.getExpiryDate());
        if (days < 0) return 2;
        if (item.getRemindDays() != null && days <= item.getRemindDays()) return 1;
        return 0;
    }

    private String getStatusText(int status) {
        switch (status) {
            case 0: return "正常";
            case 1: return "即将过期";
            case 2: return "已过期";
            case 3: return "已用完";
            case 4: return "已丢弃";
            default: return "未知";
        }
    }

    private int calculateDaysRemaining(Item item) {
        if (item.getExpiryDate() == null) return -1;
        return (int) ChronoUnit.DAYS.between(LocalDate.now(), item.getExpiryDate());
    }
}
