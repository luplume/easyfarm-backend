package com.easyfarm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easyfarm.common.Result;
import com.easyfarm.entity.dto.UserDto;
import com.easyfarm.entity.dto.UserQueryReq;
import com.easyfarm.entity.vo.UserVo;
import com.easyfarm.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 用户基础表 前端控制器
 * </p>
 *
 * @author luplume
 * @since 2025-11-07
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户相关的API")
public class UserController {

    @Autowired
    IUserService userService;

    @GetMapping("/list")
    @Operation(summary = "查询用户列表")
    public Result<List<UserVo>> list(@Valid UserQueryReq userQueryReq) {
        List<UserVo> list = userService.getUsers(userQueryReq);
        return Result.success("查询成功", list);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询用户列表")
    public Result<IPage<UserVo>> page(@Valid UserQueryReq userQueryReq) {
        return Result.success(userService.getUsersByPage(userQueryReq));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据id查询用户信息")
    public Result<UserVo> getUserById(@PathVariable Integer id) {
        UserVo user = userService.getUserById(id);
        return Result.success("查询成功", user);
    }

    @PostMapping("/add")
    @Operation(summary = "新增用户")
    public Result<?> add(@Valid @RequestBody UserDto userDto) {
        boolean result = userService.addUser(userDto);
        if (result) {
            return Result.success("用户新增成功");
        }
        return Result.fail(206, "用户新增失败");
    }
    
    @PutMapping("/update")
    @Operation(summary = "修改用户")
    public Result<?> updateById(@Valid @RequestBody UserDto userDto) {
        boolean result = userService.updateUser(userDto);
        if (result) {
            return Result.success("用户信息修改成功");
        }
        return Result.fail(205, "用户信息修改失败");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    public Result<?> delete(@PathVariable Integer id) {
        boolean result = userService.deleteUser(id);
        if (result) {
            return Result.success("用户删除成功");
        }
        return Result.fail(207, "用户删除失败");
    }
}
