package com.easyfarm.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "地址查询请求")
public class AddressQueryReq extends PageDto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "关联消费者表ID")
    private Integer consumerId;

    @Schema(description = "收货人姓名")
    private String receiver;

    @Schema(description = "收货人电话")
    private String phone;

}
