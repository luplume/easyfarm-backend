package com.easyfarm.controller;

import com.easyfarm.entity.dto.ContentOperationCreateReq;
import com.easyfarm.entity.dto.ContentOperationQueryReq;
import com.easyfarm.entity.dto.ContentOperationUpdateReq;
import com.easyfarm.entity.vo.ContentOperationVo;
import com.easyfarm.service.IContentOperationService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/content-operations")
@Tag(name = "内容运营管理", description = "内容运营相关的API")
public class ContentOperationController {

    @Autowired
    private IContentOperationService contentOperationService;

    @GetMapping
    @Operation(summary = "分页查询内容运营列表", description = "分页查询内容运营列表接口")
    public Result<IPage<ContentOperationVo>> page(@Valid ContentOperationQueryReq contentOperationQueryReq) {
        IPage<ContentOperationVo> result = contentOperationService.getContentOperationsByPage(contentOperationQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询内容运营信息", description = "根据ID查询内容运营详细信息接口")
    public Result<ContentOperationVo> getById(
            @Parameter(description = "内容ID") @PathVariable Integer id) {
        ContentOperationVo contentOperation = contentOperationService.getContentOperationById(id);
        return Result.success(contentOperation);
    }

    @PostMapping
    @Operation(summary = "新增内容运营", description = "新增内容运营信息接口")
    public Result<Void> create(@Valid @RequestBody ContentOperationCreateReq contentOperationCreateReq) {
        contentOperationService.createContentOperation(contentOperationCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新内容运营信息", description = "更新内容运营信息接口")
    public Result<Void> update(
            @Parameter(description = "内容ID") @PathVariable Integer id,
            @Valid @RequestBody ContentOperationUpdateReq contentOperationUpdateReq) {
        contentOperationUpdateReq.setId(id);
        contentOperationService.updateContentOperation(contentOperationUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除内容运营", description = "删除内容运营信息接口")
    public Result<Void> delete(
            @Parameter(description = "内容ID") @PathVariable Integer id) {
        contentOperationService.deleteContentOperation(id);
        return Result.success();
    }
}
