package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.AdminCreateReq;
import com.easyfarm.entity.dto.AdminQueryReq;
import com.easyfarm.entity.dto.AdminUpdateReq;
import com.easyfarm.entity.vo.AdminVo;
import com.easyfarm.service.IAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admins")
@Tag(name = "管理员管理", description = "管理员相关的API")
public class AdminController {

    @Autowired
    private IAdminService adminService;

    @GetMapping
    @Operation(summary = "分页查询管理员列表", description = "分页查询管理员列表接口")
    public Result<IPage<AdminVo>> page(@Valid AdminQueryReq adminQueryReq) {
        IPage<AdminVo> result = adminService.getAdminsByPage(adminQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询管理员信息", description = "根据ID查询管理员详细信息接口")
    public Result<AdminVo> getById(
            @Parameter(description = "管理员ID") @PathVariable Integer id) {
        AdminVo admin = adminService.getAdminById(id);
        return Result.success(admin);
    }

    @PostMapping
    @Operation(summary = "新增管理员", description = "新增管理员信息接口")
    public Result<Void> create(@Valid @RequestBody AdminCreateReq adminCreateReq) {
        adminService.createAdmin(adminCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新管理员信息", description = "更新管理员信息接口")
    public Result<Void> update(
            @Parameter(description = "管理员ID") @PathVariable Integer id,
            @Valid @RequestBody AdminUpdateReq adminUpdateReq) {
        adminUpdateReq.setId(id);
        adminService.updateAdmin(adminUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除管理员", description = "删除管理员信息接口")
    public Result<Void> delete(
            @Parameter(description = "管理员ID") @PathVariable Integer id) {
        adminService.deleteAdmin(id);
        return Result.success();
    }
}
