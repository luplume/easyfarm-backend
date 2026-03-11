package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "角色更新请求")
public class RoleUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "角色ID")
    @NotNull(message = "角色ID不能为空")
    private Integer id;

    @Schema(description = "角色名称")
    @Size(min = 2, max = 20, message = "角色名称长度必须在2-20个字符之间")
    private String roleName;

    @Schema(description = "角色编码")
    @Size(min = 2, max = 50, message = "角色编码长度必须在2-50个字符之间")
    @Pattern(regexp = "^[A-Z_]+$", message = "角色编码只能包含大写字母和下划线")
    private String roleCode;

    @Schema(description = "角色描述")
    @Size(max = 200, message = "角色描述长度不能超过200个字符")
    private String description;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}
