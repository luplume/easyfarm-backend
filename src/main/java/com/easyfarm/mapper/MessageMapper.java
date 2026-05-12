package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.Message;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.vo.MessageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    IPage<MessageVO> selectMessagePage(
            Page<MessageVO> page,
            @Param("sessionId") Long sessionId,
            @Param("identityId") Integer identityId,
            @Param("identityType") String identityType
    );
}
