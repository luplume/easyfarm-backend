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
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户相关的API")
public class UserController {

    @Autowired
    IUserService userService;

    /**
     * 查询用户列表
     * @param userQueryReq 查询参数
     * @return 用户列表
     */
    @GetMapping("/list")
    @Operation(summary = "查询用户列表", description = "查询用户列表接口")
    public Result<List<UserVo>> list(@Valid UserQueryReq userQueryReq) {
        List<UserVo> list = userService.getUsers(userQueryReq);
        return Result.success("查询成功", list);
    }

    /**
     * 分页查询用户列表
     * @param userQueryReq 查询参数
     * @return 分页用户列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询用户列表", description = "分页查询用户列表接口")
    public Result<IPage<UserVo>> page(@Valid UserQueryReq userQueryReq) {
        return Result.success(userService.getUsersByPage(userQueryReq));
    }

    /**
     * 根据id查询用户信息
     * @param id 用户id
     * @return 用户信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询用户信息", description = "根据id查询用户信息接口")
    public Result<UserVo> getUserById(@PathVariable Integer id) {
        UserVo user = userService.getUserById(id);
        return Result.success("查询成功", user);
    }

    /**
     * 新增用户
     * @param userDto 用户信息
     * @return 新增结果
     */
    @PostMapping("/add")
    @Operation(summary = "新增用户", description = "新增用户接口")
    public Result<?> add(@Valid @RequestBody UserDto userDto) {
        boolean result = userService.addUser(userDto);
        if (result) {
            return Result.success("用户新增成功");
        }
        return Result.fail(206, "用户新增失败");
    }
    
    /**
     * 修改用户
     * @param userDto 用户信息
     * @return 修改结果
     */
    @PutMapping("/update")
    @Operation(summary = "修改用户", description = "修改用户接口")
    public Result<?> updateById(@Valid @RequestBody UserDto userDto) {
        boolean result = userService.updateUser(userDto);
        if (result) {
            return Result.success("用户信息修改成功");
        }
        return Result.fail(205, "用户信息修改失败");
    }

    /**
     * 删除用户
     * @param id 用户id
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户", description = "删除用户接口")
    public Result<?> delete(@PathVariable Integer id) {
        boolean result = userService.deleteUser(id);
        if (result) {
            return Result.success("用户删除成功");
        }
        return Result.fail(207, "用户删除失败");
    }
}
