package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "管理员更新请求")
public class AdminUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "管理员ID")
    @NotNull(message = "管理员ID不能为空")
    private Integer id;

    @Schema(description = "真实姓名")
    @Size(min = 2, max = 50, message = "真实姓名长度必须在2-50个字符之间")
    private String realName;

    @Schema(description = "管理员等级：1-普通管理员，2-超级管理员")
    private Integer adminLevel;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}
