package com.easyfarm.controller;

import com.easyfarm.service.IUserRoleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户角色管理控制器
 */
@RestController
@RequestMapping("/api/userRole")
@Tag(name = "用户角色管理", description = "用户角色相关的API")
public class UserRoleController {

    @Autowired
    private IUserRoleService userRoleService;

}
