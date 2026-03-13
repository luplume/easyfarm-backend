package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "管理员查询请求")
public class AdminQueryReq extends PageDto {

    private static final long serialVersionUID = 1L;

    @Schema(description = "真实姓名")
    @Size(max = 50, message = "真实姓名长度不能超过50个字符")
    private String realName;

    @Schema(description = "管理员等级：1-普通管理员，2-超级管理员")
    private Integer adminLevel;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "状态列表：0-禁用，1-启用")
    private List<Integer> statusList;
}
