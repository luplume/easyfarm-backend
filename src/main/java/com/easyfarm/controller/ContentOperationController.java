package com.easyfarm.controller;

import com.easyfarm.entity.ContentOperation;
import com.easyfarm.service.IContentOperationService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.ContentOperationQueryReq;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api/content-operation")
@Tag(name = "内容运营管理", description = "内容运营相关的API")
public class ContentOperationController {

    @Autowired
    private IContentOperationService contentOperationService;

    @GetMapping("/page")
    @Operation(summary = "分页查询内容运营列表", description = "分页查询内容运营列表接口")
    public Result<?> page(@Valid ContentOperationQueryReq contentOperationQueryReq) {
        try {
            Page<ContentOperation> page = new Page<>(contentOperationQueryReq.getCurrent(), contentOperationQueryReq.getSize());
            LambdaQueryWrapper<ContentOperation> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.like(StringUtils.hasText(contentOperationQueryReq.getTitle()), ContentOperation::getTitle, contentOperationQueryReq.getTitle())
                    .eq(StringUtils.hasText(contentOperationQueryReq.getType()), ContentOperation::getType, contentOperationQueryReq.getType())
                    .eq(contentOperationQueryReq.getStatus() != null, ContentOperation::getStatus, contentOperationQueryReq.getStatus())
                    .orderByAsc(ContentOperation::getSort)
                    .orderByDesc(ContentOperation::getCreateTime);
            IPage<ContentOperation> result = contentOperationService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询内容运营信息", description = "根据ID查询内容运营详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            ContentOperation contentOperation = contentOperationService.getById(id);
            if (contentOperation != null) {
                return Result.success(contentOperation);
            }
            return Result.fail(201, "内容运营不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增内容运营", description = "新增内容运营信息接口")
    public Result<?> add(@RequestBody ContentOperation contentOperation) {
        try {
            boolean success = contentOperationService.save(contentOperation);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新内容运营信息", description = "更新内容运营信息接口")
    public Result<?> update(@RequestBody ContentOperation contentOperation) {
        try {
            boolean success = contentOperationService.updateById(contentOperation);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除内容运营", description = "删除内容运营信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = contentOperationService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
