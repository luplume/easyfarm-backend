package com.easyfarm.entity.dto;

import com.easyfarm.entity.ContentOperation;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ContentOperationQueryReq extends PageDto<ContentOperation> {

    @Schema(description = "标题")
    private String title;

    @Schema(description = "类型（资讯/活动等）")
    private String type;

    @Schema(description = "状态（0-禁用，1-启用）")
    private Integer status;

}
