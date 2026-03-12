/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 90500 (9.5.0)
 Source Host           : localhost:3306
 Source Schema         : easyfarm

 Target Server Type    : MySQL
 Target Server Version : 90500 (9.5.0)
 File Encoding         : 65001

 Script Name           : db_changelog.sql
 Description           : 数据库变更记录脚本
 Author                : system
 Create Date           : 2026-03-12

 Usage:
   - 每次数据库结构变更，在此文件末尾追加变更记录
   - 同时更新 easyfarm.sql 主脚本保持最新完整结构
   - 格式：日期 + 变更说明 + SQL语句 + 回滚语句
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =====================================================
-- 变更记录
-- =====================================================

-- =====================================================
-- [2026-03-12] farmer表和product表结构优化
-- Author: system
-- =====================================================

-- 变更说明:
-- 1. farmer表:
--    - 新增字段: province, city, district, detail_address, remark
--    - 重命名字段: auth_status -> status, auth_file_url -> certification_image
--    - 删除字段: farm_name, farm_address
-- 2. product表:
--    - 新增字段: updated_time

-- 执行SQL:
ALTER TABLE `farmer` 
  ADD COLUMN `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '省份' AFTER `id_card`,
  ADD COLUMN `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '城市' AFTER `province`,
  ADD COLUMN `district` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '区/县' AFTER `city`,
  ADD COLUMN `detail_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '详细地址' AFTER `district`,
  ADD COLUMN `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注' AFTER `status`;

ALTER TABLE `farmer` 
  CHANGE COLUMN `auth_status` `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-未认证，1-待审核，2-已认证，3-认证失败，4-禁用',
  CHANGE COLUMN `auth_file_url` `certification_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '认证图片';

ALTER TABLE `farmer` 
  DROP COLUMN `farm_name`,
  DROP COLUMN `farm_address`;

ALTER TABLE `product` 
  ADD COLUMN `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `created_time`;

-- 回滚SQL:
-- ALTER TABLE `farmer` 
--   DROP COLUMN `province`,
--   DROP COLUMN `city`,
--   DROP COLUMN `district`,
--   DROP COLUMN `detail_address`,
--   DROP COLUMN `remark`;
-- 
-- ALTER TABLE `farmer` 
--   CHANGE COLUMN `status` `auth_status` tinyint NULL DEFAULT 0 COMMENT '认证状态：0-未认证，1-审核中，2-已认证，3-认证失败',
--   CHANGE COLUMN `certification_image` `auth_file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '认证文件地址';
-- 
-- ALTER TABLE `farmer` 
--   ADD COLUMN `farm_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '农场/农户名称' AFTER `id_card`,
--   ADD COLUMN `farm_address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '农场地址' AFTER `farm_name`;
-- 
-- ALTER TABLE `product` 
--   DROP COLUMN `updated_time`;

-- =====================================================
-- [YYYY-MM-DD] 变更标题
-- Author: xxx
-- =====================================================

-- 变更说明:
-- 1. xxx表:
--    - 变更内容

-- 执行SQL:
-- (在此添加SQL语句)

-- 回滚SQL:
-- (在此添加回滚SQL语句)

-- =====================================================
-- End of changelog
-- =====================================================

SET FOREIGN_KEY_CHECKS = 1;
