package com.easyfarm.mapper;

import com.easyfarm.entity.TracePlant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TracePlantMapper extends BaseMapper<TracePlant> {

    TracePlant selectByTraceabilityId(@Param("traceabilityId") Integer traceabilityId);
}
