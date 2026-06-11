package com.inventory.system.controller;

import com.inventory.system.common.PageResult;
import com.inventory.system.common.Result;
import com.inventory.system.dto.ConsumeDTO;
import com.inventory.system.dto.ItemDTO;
import com.inventory.system.dto.ItemQueryDTO;
import com.inventory.system.service.ItemService;
import com.inventory.system.utils.SecurityUtils;
import com.inventory.system.vo.ItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/items")
public class ItemController {

    @Autowired
    private ItemService itemService;

    private static final String UPLOAD_DIR = "E:/3/java02/BIG/uploads/item-images/";

    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.matches(".*\\.(jpg|jpeg|png|gif|webp)$")) {
            return Result.error("只支持图片文件(jpg、png、gif、webp)");
        }

        try {
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String fileName = UUID.randomUUID().toString() + "." +
                    originalFilename.substring(originalFilename.lastIndexOf('.') + 1);
            File dest = new File(UPLOAD_DIR + fileName);
            file.transferTo(dest);

            String imageUrl = "/item/images/" + fileName;
            return Result.success(imageUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    @PostMapping
    public Result<ItemVO> addItem(@RequestBody @Validated ItemDTO itemDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(itemService.addItem(userId, itemDTO));
    }

    @PutMapping("/{id}")
    public Result<ItemVO> updateItem(@PathVariable Long id, @RequestBody @Validated ItemDTO itemDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        itemDTO.setId(id);
        return Result.success(itemService.updateItem(userId, itemDTO));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        itemService.deleteItem(userId, id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<ItemVO> getItemDetail(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(itemService.getItemDetail(userId, id));
    }

    @GetMapping
    public Result<PageResult<ItemVO>> getItemList(ItemQueryDTO queryDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(itemService.getItemList(userId, queryDTO));
    }

    @PostMapping("/{id}/consume")
    public Result<Void> consumeItem(@PathVariable Long id, @RequestBody @Validated ConsumeDTO consumeDTO) {
        Long userId = SecurityUtils.getCurrentUserId();
        consumeDTO.setItemId(id);
        itemService.consumeItem(userId, consumeDTO);
        return Result.success();
    }

    @PostMapping("/{id}/used-up")
    public Result<Void> markAsUsedUp(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        itemService.markAsUsedUp(userId, id);
        return Result.success();
    }

    @DeleteMapping("/{id}/discard")
    public Result<Void> discardItem(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        itemService.discardItem(userId, id);
        return Result.success();
    }

    @GetMapping("/expiring")
    public Result<List<ItemVO>> getExpiringItems() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(itemService.getExpiringItems(userId));
    }

    @GetMapping("/expired")
    public Result<List<ItemVO>> getExpiredItems() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(itemService.getExpiredItems(userId));
    }
}

