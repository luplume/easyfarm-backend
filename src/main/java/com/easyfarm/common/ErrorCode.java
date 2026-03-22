package com.easyfarm.common;

import lombok.Getter;

@Getter
public enum ErrorCode {

    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "用户未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问该资源"),
    NOT_FOUND(404, "资源不存在"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    BUSINESS_ERROR(201, "操作失败"),

    USER_NOT_FOUND(201, "用户不存在"),
    USER_DISABLED(201, "账号已禁用"),
    USER_LOCKED(201, "登录失败次数过多，请稍后再试"),
    PASSWORD_ERROR(201, "密码错误"),
    USERNAME_EXISTS(201, "用户名已存在"),
    PHONE_EXISTS(201, "手机号已被注册"),

    FARMER_NOT_FOUND(201, "农户不存在"),
    FARMER_NOT_CERTIFIED(201, "您还不是农户，请先申请农户认证"),
    FARMER_IDCARD_EXISTS(201, "该身份证号已被其他用户使用"),
    FARMER_ALREADY_CERTIFIED(201, "您已完成认证，无需重复提交"),
    FARMER_DISABLED(201, "您的认证已被禁用，请联系管理员"),
    FARMER_NOT_AUDITING(201, "该农户不在待审核状态，无法审核"),

    SHOP_NOT_FOUND(201, "店铺不存在"),
    SHOP_EXISTS(201, "您已有店铺，不能重复创建"),

    PRODUCT_NOT_FOUND(201, "商品不存在"),
    PRODUCT_NO_PERMISSION(201, "您无权操作此商品"),
    PRODUCT_STOCK_INSUFFICIENT(201, "商品库存不足"),
    NOT_FARMER(201, "您不是农户，无法创建商品"),

    ORDER_NOT_FOUND(201, "订单不存在"),
    ORDER_STATUS_ERROR(201, "订单状态不正确"),
    ORDER_CANCEL_ERROR(201, "只有待支付或待发货的订单可以取消"),
    ORDER_SHIP_ERROR(201, "只有待发货的订单可以发货"),
    ORDER_RECEIVE_ERROR(201, "只有已发货的订单可以确认收货"),

    CART_NOT_FOUND(201, "购物车记录不存在"),

    ADDRESS_NOT_FOUND(201, "收货地址不存在"),
    ADDRESS_NO_PERMISSION(201, "无权操作此地址"),

    CONSUMER_NOT_FOUND(201, "消费者不存在"),
    CONSUMER_EXISTS(201, "该用户已存在消费者信息"),

    ADMIN_NOT_FOUND(201, "管理员不存在"),
    ADMIN_EXISTS(201, "该用户已存在管理员信息"),

    ROLE_NOT_FOUND(201, "角色不存在"),
    ROLE_CODE_EXISTS(201, "角色编码已存在"),
    ROLE_NAME_EXISTS(201, "角色名称已存在"),

    TOKEN_INVALID(201, "令牌无效"),
    TOKEN_EXPIRED(201, "令牌已过期"),
    TOKEN_BLACKLISTED(201, "令牌已被注销"),
    REFRESH_TOKEN_REQUIRED(201, "请使用刷新令牌");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public BusinessException asException() {
        return new BusinessException(this.code, this.message);
    }

    public BusinessException asException(String extra) {
        return new BusinessException(this.code, this.message + extra);
    }
}
