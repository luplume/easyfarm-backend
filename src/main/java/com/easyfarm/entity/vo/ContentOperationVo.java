package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "内容运营信息VO")
public class ContentOperationVo implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Integer id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "类型（资讯/活动等）")
    private String type;

    @Schema(description = "封面图地址")
    private String coverUrl;

    @Schema(description = "内容详情")
    private String contentDesc;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态（0-禁用，1-启用）")
    private Integer status;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;
}
