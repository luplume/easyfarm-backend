package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "内容运营查询请求")
public class ContentOperationQueryReq extends PageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "标题")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    @Schema(description = "类型（资讯/活动等）")
    @Size(max = 50, message = "类型长度不能超过50个字符")
    private String type;

    @Schema(description = "状态（0-禁用，1-启用）")
    private Integer status;

}
