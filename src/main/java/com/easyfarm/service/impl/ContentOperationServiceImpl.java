package com.easyfarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.BusinessException;
import com.easyfarm.entity.ContentOperation;
import com.easyfarm.entity.dto.ContentOperationCreateReq;
import com.easyfarm.entity.dto.ContentOperationQueryReq;
import com.easyfarm.entity.dto.ContentOperationUpdateReq;
import com.easyfarm.entity.vo.ContentOperationVo;
import com.easyfarm.mapper.ContentOperationMapper;
import com.easyfarm.service.IContentOperationService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class ContentOperationServiceImpl extends ServiceImpl<ContentOperationMapper, ContentOperation> implements IContentOperationService {

    @Override
    public IPage<ContentOperationVo> getContentOperationsByPage(ContentOperationQueryReq contentOperationQueryReq) {
        Page<ContentOperation> page = new Page<>(contentOperationQueryReq.getCurrent(), contentOperationQueryReq.getSize());
        LambdaQueryWrapper<ContentOperation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(contentOperationQueryReq.getTitle()), ContentOperation::getTitle, contentOperationQueryReq.getTitle())
                .eq(StringUtils.hasText(contentOperationQueryReq.getType()), ContentOperation::getType, contentOperationQueryReq.getType())
                .eq(contentOperationQueryReq.getStatus() != null, ContentOperation::getStatus, contentOperationQueryReq.getStatus())
                .orderByAsc(ContentOperation::getSort)
                .orderByDesc(ContentOperation::getCreateTime);
        IPage<ContentOperation> contentOperationPage = page(page, queryWrapper);
        
        return contentOperationPage.convert(this::convertToVo);
    }

    @Override
    public ContentOperationVo getContentOperationById(Integer id) {
        ContentOperation contentOperation = getById(id);
        if (contentOperation == null) {
            throw new BusinessException(201, "内容运营不存在");
        }
        return convertToVo(contentOperation);
    }

    @Override
    public void createContentOperation(ContentOperationCreateReq contentOperationCreateReq) throws BusinessException {
        ContentOperation contentOperation = new ContentOperation();
        BeanUtils.copyProperties(contentOperationCreateReq, contentOperation);
        contentOperation.setCreateTime(LocalDateTime.now());
        if (contentOperation.getSort() == null) {
            contentOperation.setSort(0);
        }
        save(contentOperation);
    }

    @Override
    public void updateContentOperation(ContentOperationUpdateReq contentOperationUpdateReq) throws BusinessException {
        ContentOperation existingContentOperation = getById(contentOperationUpdateReq.getId());
        if (existingContentOperation == null) {
            throw new BusinessException(201, "内容运营不存在");
        }

        BeanUtils.copyProperties(contentOperationUpdateReq, existingContentOperation, "id", "createTime");
        updateById(existingContentOperation);
    }

    @Override
    public void deleteContentOperation(Integer id) throws BusinessException {
        ContentOperation contentOperation = getById(id);
        if (contentOperation == null) {
            throw new BusinessException(201, "内容运营不存在");
        }
        removeById(id);
    }

    private ContentOperationVo convertToVo(ContentOperation contentOperation) {
        ContentOperationVo vo = new ContentOperationVo();
        BeanUtils.copyProperties(contentOperation, vo);
        return vo;
    }
}
