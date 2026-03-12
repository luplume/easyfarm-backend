package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "内容运营创建请求")
public class ContentOperationCreateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "标题")
    @NotBlank(message = "标题不能为空")
    @Size(min = 1, max = 200, message = "标题长度必须在1-200个字符之间")
    private String title;

    @Schema(description = "类型（资讯/活动等）")
    @NotBlank(message = "类型不能为空")
    @Size(max = 50, message = "类型长度不能超过50个字符")
    private String type;

    @Schema(description = "封面图地址")
    @Size(max = 500, message = "封面图地址长度不能超过500个字符")
    private String coverUrl;

    @Schema(description = "内容详情")
    @NotBlank(message = "内容详情不能为空")
    private String contentDesc;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态（0-禁用，1-启用）")
    @NotNull(message = "状态不能为空")
    private Integer status;
}
