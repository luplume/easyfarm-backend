package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "商品分类查询请求")
public class ProductCategoryQueryReq extends PageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "分类名称")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String categoryName;

    @Schema(description = "父分类名称")
    @Size(max = 50, message = "父分类名称长度不能超过50个字符")
    private String parentName;

}
