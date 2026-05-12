package com.easyfarm.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.entity.Session;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easyfarm.entity.vo.SessionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SessionMapper extends BaseMapper<Session> {

    IPage<SessionVO> selectSessionPage(
            Page<SessionVO> page,
            @Param("identityId") Integer identityId,
            @Param("identityType") String identityType
    );

    SessionVO selectSessionDetail(
            @Param("sessionId") Long sessionId,
            @Param("identityId") Integer identityId,
            @Param("identityType") String identityType
    );
}
