package com.easyfarm.service;

import com.easyfarm.entity.TracePlant;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITracePlantService extends IService<TracePlant> {

    TracePlant getByTraceabilityId(Integer traceabilityId);

    void deleteByTraceabilityId(Integer traceabilityId);
}
