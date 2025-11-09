package com.easyfarm.controller;

import com.easyfarm.common.vo.Result;
import com.easyfarm.entity.User;
import com.easyfarm.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
@RequestMapping("/user")
public class UserController {

    @Autowired
    IUserService userService;

    @GetMapping("list")
    public Result<List<User>> list() {
        List<User> list = userService.list();
        return Result.success("查询成功", list);
    }
}
