package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "内容运营更新请求")
public class ContentOperationUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    @NotNull(message = "ID不能为空")
    private Integer id;

    @Schema(description = "标题")
    @Size(min = 1, max = 200, message = "标题长度必须在1-200个字符之间")
    private String title;

    @Schema(description = "类型（资讯/活动等）")
    @Size(max = 50, message = "类型长度不能超过50个字符")
    private String type;

    @Schema(description = "封面图地址")
    @Size(max = 500, message = "封面图地址长度不能超过500个字符")
    private String coverUrl;

    @Schema(description = "内容详情")
    private String contentDesc;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态（0-禁用，1-启用）")
    private Integer status;
}
