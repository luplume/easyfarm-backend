package com.easyfarm.entity.dto;

import com.easyfarm.entity.ProductCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ProductCategoryQueryReq extends PageDto<ProductCategory> {

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "父分类ID（0表示一级分类）")
    private Integer parentId;

}
