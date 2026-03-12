package com.easyfarm.service;

import com.easyfarm.entity.ContentOperation;
import com.baomidou.mybatisplus.extension.service.IService;
import com.easyfarm.common.BusinessException;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.ContentOperationVo;

public interface IContentOperationService extends IService<ContentOperation> {

    /**
     * 获取内容运营列表
     * @param contentOperationQueryReq 查询参数
     * @return 内容运营列表
     */
    IPage<ContentOperationVo> getContentOperationsByPage(ContentOperationQueryReq contentOperationQueryReq);

    /**
     * 获取内容运营详情
     * @param id 内容运营ID
     * @return 内容运营详情
     */
    ContentOperationVo getContentOperationById(Integer id);

    /**
     * 创建内容运营
     * @param contentOperationCreateReq 创建参数
     */
    void createContentOperation(ContentOperationCreateReq contentOperationCreateReq) throws BusinessException;

    /**
     * 更新内容运营
     * @param contentOperationUpdateReq 更新参数
     */
    void updateContentOperation(ContentOperationUpdateReq contentOperationUpdateReq) throws BusinessException;

    /**
     * 删除内容运营
     * @param id 内容运营ID
     */
    void deleteContentOperation(Integer id) throws BusinessException;
}
