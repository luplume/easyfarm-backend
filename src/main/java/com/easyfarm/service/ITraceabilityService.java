package com.easyfarm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.Traceability;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.TraceabilityVO;

public interface ITraceabilityService extends IService<Traceability> {

    IPage<TraceabilityVO> getTraceabilityPage(TraceabilityQueryReq queryReq);

    TraceabilityVO getTraceabilityById(Integer id);

    TraceabilityVO getTraceabilityByCode(String traceCode);

    void createTraceability(TraceabilityCreateReq createReq) throws BusinessException;

    void updateTraceability(TraceabilityUpdateReq updateReq) throws BusinessException;

    void deleteTraceability(Integer id) throws BusinessException;

    void submitForAudit(Integer id) throws BusinessException;

    void auditTraceability(TraceabilityAuditReq auditReq) throws BusinessException;

    void publishTraceability(Integer id) throws BusinessException;

    void offlineTraceability(Integer id) throws BusinessException;
}
