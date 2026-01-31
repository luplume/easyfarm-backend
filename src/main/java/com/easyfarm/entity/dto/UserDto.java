package com.easyfarm.entity.dto;

import com.easyfarm.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 用户Dto
 * @author luplume
 * @since 2026-01-26
 */
@Data
public class UserDto {

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "账号状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "角色id列表")
    private List<Integer> roleIds;
}
