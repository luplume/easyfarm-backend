package com.easyfarm.mapper;

import com.easyfarm.entity.Consumer;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.dto.ConsumerQueryReq;
import com.easyfarm.entity.vo.ConsumerVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ConsumerMapper extends BaseMapper<Consumer> {

    IPage<ConsumerVo> selectConsumerPage(Page<ConsumerVo> page, @Param("req") ConsumerQueryReq req);
}
