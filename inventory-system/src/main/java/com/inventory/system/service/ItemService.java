package com.inventory.system.service;

import com.inventory.system.common.PageResult;
import com.inventory.system.dto.ConsumeDTO;
import com.inventory.system.dto.ItemDTO;
import com.inventory.system.dto.ItemQueryDTO;
import com.inventory.system.vo.ItemVO;

import java.util.List;

public interface ItemService {
    // 新增物品
    ItemVO addItem(Long userId, ItemDTO itemDTO);

    ItemVO updateItem(Long userId, ItemDTO itemDTO);

    void deleteItem(Long userId, Long itemId);

    ItemVO getItemDetail(Long userId, Long itemId);

    PageResult<ItemVO> getItemList(Long userId, ItemQueryDTO queryDTO);

    void consumeItem(Long userId, ConsumeDTO consumeDTO);

    void markAsUsedUp(Long userId, Long itemId);

    void discardItem(Long userId, Long itemId);

    List<ItemVO> getExpiringItems(Long userId);

    List<ItemVO> getExpiredItems(Long userId);
}

