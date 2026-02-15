package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.easyfarm.common.Result;
import com.easyfarm.entity.Admin;
import com.easyfarm.service.IAdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员管理控制器
 */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "管理员管理", description = "管理员相关的API")
public class AdminController {

    @Autowired
    private IAdminService adminService;

    /**
     * 查询管理员列表
     * @return 管理员列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询管理员列表", description = "查询管理员列表接口")
    public Result<List<Admin>> list() {
        List<Admin> list = adminService.list();
        return Result.success("查询成功", list);
    }

    /**
     * 分页查询管理员列表
     * @param current 当前页码
     * @param size 每页大小
     * @return 分页管理员列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询管理员列表", description = "分页查询管理员列表接口")
    public Result<IPage<Admin>> page(@RequestParam(defaultValue = "1") Integer current, @RequestParam(defaultValue = "10") Integer size) {
        Page<Admin> page = new Page<>(current, size);
        IPage<Admin> adminPage = adminService.page(page);
        return Result.success("查询成功", adminPage);
    }

    /**
     * 根据id查询管理员信息
     * @param id 管理员id
     * @return 管理员信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询管理员信息", description = "根据id查询管理员信息接口")
    public Result<Admin> getById(@PathVariable Integer id) {
        Admin admin = adminService.getById(id);
        return Result.success("查询成功", admin);
    }

    /**
     * 新增管理员
     * @param admin 管理员信息
     * @return 新增结果
     */
    @PostMapping("/add")
    @Operation(summary = "新增管理员", description = "新增管理员接口")
    public Result<?> add(@Valid @RequestBody Admin admin) {
        boolean result = adminService.save(admin);
        if (result) {
            return Result.success("管理员新增成功");
        }
        return Result.fail(206, "管理员新增失败");
    }

    /**
     * 修改管理员信息
     * @param admin 管理员信息
     * @return 修改结果
     */
    @PutMapping("/update")
    @Operation(summary = "修改管理员信息", description = "修改管理员信息接口")
    public Result<?> update(@Valid @RequestBody Admin admin) {
        boolean result = adminService.updateById(admin);
        if (result) {
            return Result.success("管理员信息修改成功");
        }
        return Result.fail(205, "管理员信息修改失败");
    }

    /**
     * 删除管理员
     * @param id 管理员id
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除管理员", description = "删除管理员接口")
    public Result<?> delete(@PathVariable Integer id) {
        boolean result = adminService.removeById(id);
        if (result) {
            return Result.success("管理员删除成功");
        }
        return Result.fail(207, "管理员删除失败");
    }
}
