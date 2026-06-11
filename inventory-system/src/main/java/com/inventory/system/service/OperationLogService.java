package com.inventory.system.service;

import com.inventory.system.common.PageResult;
import com.inventory.system.entity.OperationLog;

public interface OperationLogService {

    void saveLog(OperationLog log);

    PageResult<OperationLog> getLogList(Integer pageNum, Integer pageSize);
}
