package com.inventory.system.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.inventory.system.entity.SaleListing;
import com.inventory.system.entity.SaleTransaction;
import com.inventory.system.mapper.SaleListingMapper;
import com.inventory.system.mapper.SaleTransactionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SaleTask {

    @Autowired
    private SaleTransactionMapper saleTransactionMapper;

    @Autowired
    private SaleListingMapper saleListingMapper;

    @Scheduled(cron = "0 */5 * * * ?")
    @Transactional
    public void autoCancelExpiredOrders() {
        System.out.println("[定时任务] 开始扫描超时未支付订单...");
        LocalDateTime thirtyMinutesAgo = LocalDateTime.now().minusMinutes(30);
        LambdaQueryWrapper<SaleTransaction> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SaleTransaction::getStatus, 0).le(SaleTransaction::getCreateTime, thirtyMinutesAgo);

        List<SaleTransaction> expiredOrders = saleTransactionMapper.selectList(wrapper);
        if (expiredOrders.isEmpty()) {
            System.out.println("[定时任务] 没有发现超时订单");
            return;
        }

        System.out.println("[定时任务] 发现 " + expiredOrders.size() + " 个超时订单，开始自动取消...");
        for (SaleTransaction transaction : expiredOrders) {
            try {
                transaction.setStatus(4);
                transaction.setCancelType(1); // 1-超时取消
                saleTransactionMapper.updateById(transaction);

                SaleListing sale = saleListingMapper.selectById(transaction.getSaleId());
                if (sale != null) {
                    sale.setQuantity(sale.getQuantity() + transaction.getQuantity());
                    if (sale.getStatus() == 3 && sale.getQuantity() > 0) sale.setStatus(1);
                    saleListingMapper.updateById(sale);
                }
                System.out.println("[定时任务] 订单 " + transaction.getId() + " 已自动取消");
            } catch (Exception e) {
                System.err.println("[定时任务] 处理订单 " + transaction.getId() + " 失败: " + e.getMessage());
            }
        }
    }
}
