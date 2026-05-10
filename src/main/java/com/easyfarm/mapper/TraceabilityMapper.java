package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Traceability;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.dto.TraceabilityQueryReq;
import com.easyfarm.entity.vo.TraceabilityVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TraceabilityMapper extends BaseMapper<Traceability> {

    IPage<TraceabilityVO> selectTraceabilityPage(
            IPage<TraceabilityVO> page,
            @Param("queryReq") TraceabilityQueryReq queryReq
    );

    TraceabilityVO selectTraceabilityById(@Param("id") Integer id);

    String selectMaxTraceCodeByPrefix(@Param("prefix") String prefix);
}
