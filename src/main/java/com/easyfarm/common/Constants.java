package com.easyfarm.common;

public class Constants {

    /** 状态常量 */
    public static final Integer STATUS_ENABLED = 1; // 启用
    public static final Integer STATUS_DISABLED = 0; // 禁用

    /** 角色常量 */
    public static final Integer ROLE_SUPER_ID = 1;
    public static final Integer ROLE_ADMIN_ID = 2;
    public static final Integer ROLE_CONSUMER_ID = 3;
    public static final Integer ROLE_FARMER_ID = 4;
    public static final String ROLE_SUPER_CODE = "SUPER";
    public static final String ROLE_ADMIN_CODE = "ADMIN";
    public static final String ROLE_CONSUMER_CODE = "CONSUMER";
    public static final String ROLE_FARMER_CODE = "FARMER";

    /** 管理员常量 */
    public static final Integer ADMIN_LEVEL_SUPER = 1; // 超级管理员
    public static final Integer ADMIN_LEVEL_NORMAL = 2; // 普通管理员

    /** 农户状态常量 */
    public static final Integer FARMER_STATUS_PENDING = 0; // 未认证
    public static final Integer FARMER_STATUS_AUDITING = 1; // 待审核
    public static final Integer FARMER_STATUS_APPROVED = 2; // 已认证
    public static final Integer FARMER_STATUS_FAILED = 3; // 认证失败
    public static final Integer FARMER_STATUS_DISABLED = 4; // 禁用

    /** 产品编号常量 */
    public static final String PRODUCT_CODE_PREFIX = "PROD";

    /** 商品状态常量 */
    public static final Integer PRODUCT_STATUS_OFFLINE = 0; // 下架
    public static final Integer PRODUCT_STATUS_ONLINE = 1; // 上架

    /** 订单状态常量 */
    public static final Integer ORDER_STATUS_PENDING_PAYMENT = 0; // 待支付
    public static final Integer ORDER_STATUS_PENDING_SHIP = 1; // 待发货
    public static final Integer ORDER_STATUS_SHIPPED = 2; // 已发货
    public static final Integer ORDER_STATUS_COMPLETED = 3; // 已完成
    public static final Integer ORDER_STATUS_CANCELLED = 4; // 已取消
    public static final Integer ORDER_STATUS_REFUNDED = 5; // 已退款

    /** 溯源码前缀 */
    public static final String TRACE_CODE_PREFIX = "TR";

    /** 溯源状态常量 */
    public static final Integer TRACE_STATUS_DRAFT = 0; // 草稿
    public static final Integer TRACE_STATUS_PUBLISHED = 1; // 已发布
    public static final Integer TRACE_STATUS_OFFLINE = 2; // 已下架

    /** 溯源审核状态常量 */
    public static final Integer TRACE_AUDIT_STATUS_PENDING = 0; // 待审核
    public static final Integer TRACE_AUDIT_STATUS_APPROVED = 1; // 已通过
    public static final Integer TRACE_AUDIT_STATUS_REJECTED = 2; // 未通过

    /** 消息类型常量 */
    public static final Integer MSG_TYPE_TEXT = 1; // 文本消息
    public static final Integer MSG_TYPE_IMAGE = 2; // 图片消息
    public static final Integer MSG_TYPE_ORDER = 3; // 订单卡片
    public static final Integer MSG_TYPE_PRODUCT = 4; // 商品卡片
    public static final Integer MSG_TYPE_AI = 5; // AI消息
    public static final Integer MSG_TYPE_TRANSFER = 6; // 转人工请求

    /** 消息状态常量 */
    public static final Integer MSG_STATUS_RECALLED = 0; // 已撤回
    public static final Integer MSG_STATUS_NORMAL = 1; // 正常

    /** AI客服相关常量 */
    public static final String IDENTITY_TYPE_AI = "AI_SYSTEM";
    public static final Integer AI_SYSTEM_ID = 0;
    public static final String AI_SYSTEM_NAME = "AI客服";
    public static final String AI_SYSTEM_AVATAR = "/static/service.png";
    public static final String AI_MODEL_FARMER_ASSISTANT = "farmer_assistant";
    public static final String AI_MODEL_PLATFORM_SERVICE = "platform_service";

}
