package com.easyfarm.mapper;

import com.easyfarm.entity.TraceOrigin;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TraceOriginMapper extends BaseMapper<TraceOrigin> {

    TraceOrigin selectByTraceabilityId(@Param("traceabilityId") Integer traceabilityId);
}
