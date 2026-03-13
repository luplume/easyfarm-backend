package com.easyfarm.controller;

import com.easyfarm.entity.dto.*;
import com.easyfarm.entity.vo.AddressVo;
import com.easyfarm.service.IAddressService;
import com.easyfarm.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/addresses")
@Tag(name = "收货地址管理", description = "收货地址相关的API")
public class AddressController {

    @Autowired
    private IAddressService addressService;

    @GetMapping
    @Operation(summary = "分页查询收货地址列表", description = "分页查询收货地址列表接口")
    public Result<IPage<AddressVo>> page(@Valid AddressQueryReq addressQueryReq) {
        IPage<AddressVo> result = addressService.getAddressesByPage(addressQueryReq);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询收货地址信息", description = "根据ID查询收货地址详细信息接口")
    public Result<AddressVo> getById(
            @Parameter(description = "收货地址ID") @PathVariable Integer id) {
        AddressVo address = addressService.getAddressById(id);
        return Result.success(address);
    }

    @PostMapping
    @Operation(summary = "新增收货地址", description = "新增收货地址信息接口")
    public Result<Void> create(@Valid @RequestBody AddressCreateReq addressCreateReq) {
        addressService.createAddress(addressCreateReq);
        return Result.success();
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新收货地址信息", description = "更新收货地址信息接口")
    public Result<Void> update(
            @Parameter(description = "收货地址ID") @PathVariable Integer id,
            @Valid @RequestBody AddressUpdateReq addressUpdateReq) {
        addressUpdateReq.setId(id);
        addressService.updateAddress(addressUpdateReq);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除收货地址", description = "删除收货地址信息接口")
    public Result<Void> delete(
            @Parameter(description = "收货地址ID") @PathVariable Integer id) {
        addressService.deleteAddress(id);
        return Result.success();
    }

    @PutMapping("/{id}/default")
    @Operation(summary = "设置默认地址", description = "设置默认收货地址接口")
    public Result<Void> setDefault(
            @Parameter(description = "收货地址ID") @PathVariable Integer id,
            @Parameter(description = "消费者ID") @RequestParam Integer consumerId) {
        addressService.setDefaultAddress(id, consumerId);
        return Result.success();
    }
}
