package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.easyfarm.entity.TraceScanLog;
import com.easyfarm.entity.Traceability;
import com.easyfarm.mapper.TraceScanLogMapper;
import com.easyfarm.mapper.TraceabilityMapper;
import com.easyfarm.service.ITraceScanLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TraceScanLogServiceImpl extends ServiceImpl<TraceScanLogMapper, TraceScanLog> implements ITraceScanLogService {

    @Autowired
    private TraceabilityMapper traceabilityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void logScan(Integer traceabilityId, String traceCode, String scanIp, String userAgent) {
        TraceScanLog scanLog = new TraceScanLog();
        scanLog.setTraceabilityId(traceabilityId);
        scanLog.setTraceCode(traceCode);
        scanLog.setScanTime(LocalDateTime.now());
        scanLog.setScanIp(scanIp);
        scanLog.setUserAgent(userAgent);
        
        save(scanLog);

        Traceability traceability = traceabilityMapper.selectById(traceabilityId);
        if (traceability != null) {
            traceabilityMapper.updateById(traceability);
        }
    }
}
