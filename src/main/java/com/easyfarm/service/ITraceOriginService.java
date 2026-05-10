package com.easyfarm.service;

import com.easyfarm.entity.TraceOrigin;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITraceOriginService extends IService<TraceOrigin> {

    TraceOrigin getByTraceabilityId(Integer traceabilityId);

    void deleteByTraceabilityId(Integer traceabilityId);
}
