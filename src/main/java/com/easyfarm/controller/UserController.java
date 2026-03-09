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

@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户相关的API")
public class UserController {

    @Autowired
    IUserService userService;

    @GetMapping
    @Operation(summary = "分页查询用户列表", description = "分页查询用户列表接口")
    public Result<IPage<UserVo>> page(@Valid UserQueryReq userQueryReq) {
        return Result.success(userService.getUsersByPage(userQueryReq));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据id查询用户信息", description = "根据id查询用户信息接口")
    public Result<UserVo> getById(@PathVariable Integer id) {
        return Result.success(userService.getUserById(id));
    }

    @PostMapping
    @Operation(summary = "新增用户", description = "新增用户接口")
    public Result<Void> add(@Valid @RequestBody UserDto userDto) {
        userService.addUser(userDto);
        return Result.success();
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "修改用户", description = "修改用户接口")
    public Result<Void> update(@PathVariable Integer id, @Valid @RequestBody UserDto userDto) {
        userDto.setId(id);
        userService.updateUser(userDto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "删除用户接口")
    public Result<Void> delete(@PathVariable Integer id) {
        userService.deleteUser(id);
        return Result.success();
    }
}
