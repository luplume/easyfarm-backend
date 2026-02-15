package com.easyfarm.controller;

import com.easyfarm.entity.Address;
import com.easyfarm.service.IAddressService;
import com.easyfarm.common.Result;
import com.easyfarm.common.BusinessException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.easyfarm.entity.dto.AddressQueryReq;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;

@RestController
@RequestMapping("/api/address")
@Tag(name = "收货地址管理", description = "收货地址相关的API")
public class AddressController {

    @Autowired
    private IAddressService addressService;

    @GetMapping("/page")
    @Operation(summary = "分页查询收货地址列表", description = "分页查询收货地址列表接口")
    public Result<?> page(@Valid AddressQueryReq addressQueryReq) {
        try {
            Page<Address> page = new Page<>(addressQueryReq.getCurrent(), addressQueryReq.getSize());
            LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(addressQueryReq.getConsumerId() != null, Address::getConsumerId, addressQueryReq.getConsumerId())
                    .like(StringUtils.hasText(addressQueryReq.getReceiver()), Address::getReceiver, addressQueryReq.getReceiver())
                    .eq(StringUtils.hasText(addressQueryReq.getPhone()), Address::getPhone, addressQueryReq.getPhone())
                    .orderByDesc(Address::getCreatedTime);
            IPage<Address> result = addressService.page(page, queryWrapper);
            return Result.success(result);
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询收货地址信息", description = "根据ID查询收货地址详细信息接口")
    public Result<?> getById(@PathVariable Integer id) {
        try {
            Address address = addressService.getById(id);
            if (address != null) {
                return Result.success(address);
            }
            return Result.fail(201, "收货地址不存在");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PostMapping("/add")
    @Operation(summary = "新增收货地址", description = "新增收货地址信息接口")
    public Result<?> add(@RequestBody Address address) {
        try {
            boolean success = addressService.save(address);
            if (success) {
                return Result.success("新增成功");
            }
            return Result.fail(201, "新增失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @PutMapping("/update")
    @Operation(summary = "更新收货地址信息", description = "更新收货地址信息接口")
    public Result<?> update(@RequestBody Address address) {
        try {
            boolean success = addressService.updateById(address);
            if (success) {
                return Result.success("更新成功");
            }
            return Result.fail(201, "更新失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除收货地址", description = "删除收货地址信息接口")
    public Result<?> delete(@PathVariable Integer id) {
        try {
            boolean success = addressService.removeById(id);
            if (success) {
                return Result.success("删除成功");
            }
            return Result.fail(201, "删除失败");
        } catch (BusinessException e) {
            return Result.fail(e.getCode(), e.getMessage());
        }
    }
}
