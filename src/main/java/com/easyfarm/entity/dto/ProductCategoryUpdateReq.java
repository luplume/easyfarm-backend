package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "商品分类更新请求")
public class ProductCategoryUpdateReq implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "分类ID", hidden = true)
    private Integer id;

    @Schema(description = "分类名称")
    @Size(min = 1, max = 50, message = "分类名称长度必须在1-50个字符之间")
    private String categoryName;

    @Schema(description = "父分类ID（0表示一级分类）")
    private Integer parentId;

    @Schema(description = "排序权重（值越小越靠前）")
    private Integer sort;
}
