package com.easyfarm.entity.dto;

import com.easyfarm.entity.Address;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class AddressQueryReq extends PageDto<Address> {

    @Schema(description = "关联消费者表ID")
    private Integer consumerId;

    @Schema(description = "收货人姓名")
    private String receiver;

    @Schema(description = "收货人电话")
    private String phone;

}
