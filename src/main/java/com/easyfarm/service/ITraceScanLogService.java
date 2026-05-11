package com.easyfarm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.entity.TraceScanLog;

public interface ITraceScanLogService extends IService<TraceScanLog> {

    void logScan(Integer traceabilityId, String traceCode, String scanIp, String userAgent);
}
