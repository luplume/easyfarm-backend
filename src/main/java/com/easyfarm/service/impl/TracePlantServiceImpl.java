package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.TracePlant;
import com.easyfarm.mapper.TracePlantMapper;
import com.easyfarm.service.ITracePlantService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class TracePlantServiceImpl extends ServiceImpl<TracePlantMapper, TracePlant> implements ITracePlantService {

    @Override
    public TracePlant getByTraceabilityId(Integer traceabilityId) {
        return baseMapper.selectByTraceabilityId(traceabilityId);
    }

    @Override
    public void deleteByTraceabilityId(Integer traceabilityId) {
        remove(new LambdaQueryWrapper<TracePlant>()
                .eq(TracePlant::getTraceabilityId, traceabilityId));
    }
}
