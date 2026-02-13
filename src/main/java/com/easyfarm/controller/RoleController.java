package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.Role;
import com.easyfarm.entity.dto.RoleQueryReq;
import com.easyfarm.service.IRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

/**
 * <p>
 * 角色表 前端控制器
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@RestController
@RequestMapping("/api/role")
@Tag(name = "角色管理", description = "角色相关的API")
public class RoleController {

    @Autowired
    private IRoleService roleService;

    /**
     * 查询角色列表
     * @return 角色列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询角色列表", description = "获取系统中的角色列表")
    public Result<List<Role>> list() {
        List<Role> roleList = roleService.getRoles();
        return Result.success("查询成功", roleList);
    }

    /**
     * 分页查询角色列表
     * @param roleQueryReq 角色查询请求
     * @return 分页角色列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询角色列表", description = "分页获取系统中的角色列表")
    public Result<IPage<Role>> page(@ModelAttribute RoleQueryReq roleQueryReq) {
        System.out.println("接收到的参数:" + roleQueryReq);
        IPage<Role> rolePage = roleService.getRolesByPage(roleQueryReq);
        return Result.success("查询成功", rolePage);
    }

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询角色", description = "根据角色ID获取角色详细信息")
    public Result<Role> getById(@PathVariable Integer id) {
        Role role = roleService.getRoleById(id);
        if (role != null) {
            return Result.success("查询成功", role);
        }
        return Result.fail(204, "角色不存在");
    }

    /**
     * 新增角色
     * @param role 角色信息
     * @return 新增结果
     */
    @PostMapping("/add")
    @Operation(summary = "新增角色", description = "创建新的角色")
    public Result<?> addRole(@Valid @RequestBody Role role) {
        boolean result = roleService.addRole(role);
        if (result) {
            return Result.success("角色新增成功");
        }
        return Result.fail(205, "角色新增失败");
    }

    /**
     * 更新角色
     * @param role 角色信息
     * @return 更新结果
     */
    @PutMapping("/update")
    @Operation(summary = "更新角色", description = "更新角色信息")
    public Result<?> updateRole(@Valid @RequestBody Role role) {
        boolean result = roleService.updateRole(role);
        if (result) {
            return Result.success("角色更新成功");
        }
        return Result.fail(206, "角色更新失败");
    }

    /**
     * 删除角色
     * @param id 角色ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "根据角色ID删除角色")
    public Result<?> deleteRole(@PathVariable Integer id) {
        boolean result = roleService.deleteRole(id);
        if (result) {
            return Result.success("角色删除成功");
        }
        return Result.fail(207, "角色删除失败");
    }

}