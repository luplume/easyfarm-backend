package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.Role;
import com.easyfarm.entity.dto.RoleQueryReq;
import com.easyfarm.entity.dto.RoleCreateReq;
import com.easyfarm.entity.dto.RoleUpdateReq;
import com.easyfarm.service.IRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@Tag(name = "角色管理", description = "角色相关的API")
public class RoleController {

    @Autowired
    private IRoleService roleService;

    @GetMapping
    @Operation(summary = "分页查询角色列表", description = "分页查询角色列表接口")
    public Result<IPage<Role>> page(@Valid RoleQueryReq roleQueryReq) {
        IPage<Role> result = roleService.getRolesByPage(roleQueryReq);
        return Result.success(result);
    }

    @GetMapping("/list")
    @Operation(summary = "查询角色列表", description = "获取系统中的角色列表")
    public Result<List<Role>> list() {
        List<Role> roleList = roleService.getRoles();
        return Result.success(roleList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询角色", description = "根据角色ID获取角色详细信息接口")
    public Result<Role> getById(
            @Parameter(description = "角色ID") @PathVariable Integer id) {
        Role role = roleService.getRoleById(id);
        return Result.success(role);
    }

    @PostMapping
    @Operation(summary = "新增角色", description = "新增角色信息接口")
    public Result<Void> create(@Valid @RequestBody RoleCreateReq roleCreateReq) {
        roleService.createRole(roleCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新角色", description = "更新角色信息接口")
    public Result<Void> update(
            @Parameter(description = "角色ID") @PathVariable Integer id,
            @Valid @RequestBody RoleUpdateReq roleUpdateReq) {
        roleUpdateReq.setId(id);
        roleService.updateRole(roleUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "删除角色信息接口")
    public Result<Void> delete(
            @Parameter(description = "角色ID") @PathVariable Integer id) {
        roleService.deleteRole(id);
        return Result.success();
    }
}
