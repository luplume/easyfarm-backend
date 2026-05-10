package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "农户入驻申请进度VO")
public class FarmerApplyProgressVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "农户ID")
    private Integer farmerId;

    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "店铺名称")
    private String shopName;

    @Schema(description = "店铺头像")
    private String shopAvatar;

    @Schema(description = "审核状态：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用")
    private Integer status;

    @Schema(description = "审核状态描述")
    private String statusDesc;

    @Schema(description = "审核备注")
    private String remark;

    @Schema(description = "认证时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime authTime;

    @Schema(description = "所在地区")
    private String region;

    @Schema(description = "入驻时间")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @Schema(description = "店铺编号")
    private String shopCode;

    @Schema(description = "审核进度时间线")
    private List<TimelineItem> timeline;

    @Data
    @Schema(description = "时间线项")
    public static class TimelineItem implements Serializable {
        private static final long serialVersionUID = 1L;

        @Schema(description = "步骤名称")
        private String name;

        @Schema(description = "步骤描述")
        private String desc;

        @Schema(description = "时间")
        @JsonFormat(pattern = "MM-dd HH:mm", timezone = "GMT+8")
        private LocalDateTime time;

        @Schema(description = "是否完成")
        private Boolean completed;
    }
}
