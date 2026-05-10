package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.TraceOrigin;
import com.easyfarm.mapper.TraceOriginMapper;
import com.easyfarm.service.ITraceOriginService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class TraceOriginServiceImpl extends ServiceImpl<TraceOriginMapper, TraceOrigin> implements ITraceOriginService {

    @Override
    public TraceOrigin getByTraceabilityId(Integer traceabilityId) {
        return baseMapper.selectByTraceabilityId(traceabilityId);
    }

    @Override
    public void deleteByTraceabilityId(Integer traceabilityId) {
        remove(new LambdaQueryWrapper<TraceOrigin>()
                .eq(TraceOrigin::getTraceabilityId, traceabilityId));
    }
}
