package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "用户角色更新请求")
public class UserRoleUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @NotNull(message = "ID不能为空")
    private Integer id;

    @Schema(description = "用户ID")
    @NotNull(message = "用户ID不能为空")
    private Integer userId;

    @Schema(description = "角色ID")
    @NotNull(message = "角色ID不能为空")
    private Integer roleId;
}
