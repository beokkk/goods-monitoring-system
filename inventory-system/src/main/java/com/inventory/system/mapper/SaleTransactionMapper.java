package com.inventory.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.inventory.system.entity.SaleTransaction;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SaleTransactionMapper extends BaseMapper<SaleTransaction> {
}
