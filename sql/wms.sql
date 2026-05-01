DROP DATABASE IF EXISTS `wms_db`;
CREATE DATABASE `wms_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `wms_db`;

DROP TABLE IF EXISTS `outbound_detail`;
DROP TABLE IF EXISTS `outbound_order`;
DROP TABLE IF EXISTS `inbound_detail`;
DROP TABLE IF EXISTS `inbound_order`;
DROP TABLE IF EXISTS `goods`;
DROP TABLE IF EXISTS `warehouse`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '登录用户名',
  `password` VARCHAR(64) NOT NULL COMMENT '加密密码',
  `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
  `role` VARCHAR(20) NOT NULL COMMENT '角色：admin/employee',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='用户表';

CREATE TABLE `warehouse` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
  `address` VARCHAR(255) NOT NULL COMMENT '仓库地址',
  `manager` VARCHAR(50) DEFAULT NULL COMMENT '负责人',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT='仓库表';

CREATE TABLE `goods` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `category` VARCHAR(50) NOT NULL COMMENT '商品分类',
  `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '当前库存',
  `unit` VARCHAR(20) DEFAULT '件' COMMENT '单位',
  `warehouse_id` BIGINT NOT NULL COMMENT '所属仓库ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  CONSTRAINT `fk_goods_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`)
) COMMENT='商品表';

CREATE TABLE `inbound_order` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '入库单号',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  CONSTRAINT `fk_inbound_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`),
  CONSTRAINT `fk_inbound_user` FOREIGN KEY (`operator_id`) REFERENCES `user` (`id`)
) COMMENT='入库单表';

CREATE TABLE `inbound_detail` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '入库单ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `quantity` INT NOT NULL COMMENT '数量',
  `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
  `subtotal` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '小计',
  CONSTRAINT `fk_inbound_detail_order` FOREIGN KEY (`order_id`) REFERENCES `inbound_order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_inbound_detail_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods` (`id`)
) COMMENT='入库明细表';

CREATE TABLE `outbound_order` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(50) NOT NULL UNIQUE COMMENT '出库单号',
  `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
  `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
  `total_amount` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '总金额',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  CONSTRAINT `fk_outbound_warehouse` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`),
  CONSTRAINT `fk_outbound_user` FOREIGN KEY (`operator_id`) REFERENCES `user` (`id`)
) COMMENT='出库单表';

CREATE TABLE `outbound_detail` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '出库单ID',
  `goods_id` BIGINT NOT NULL COMMENT '商品ID',
  `quantity` INT NOT NULL COMMENT '数量',
  `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '单价',
  `subtotal` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '小计',
  CONSTRAINT `fk_outbound_detail_order` FOREIGN KEY (`order_id`) REFERENCES `outbound_order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_outbound_detail_goods` FOREIGN KEY (`goods_id`) REFERENCES `goods` (`id`)
) COMMENT='出库明细表';

INSERT INTO `user` (`username`, `password`, `real_name`, `role`, `phone`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'admin', '13800000000'),
('staff', 'e10adc3949ba59abbe56e057f20f883e', '仓库员工', 'employee', '13900000000');

INSERT INTO `warehouse` (`name`, `address`, `manager`, `phone`) VALUES
('一号仓库', '上海市浦东新区仓储路88号', '张主管', '021-10000001'),
('二号仓库', '上海市闵行区物流大道18号', '李主管', '021-10000002');

INSERT INTO `goods` (`name`, `category`, `price`, `stock`, `unit`, `warehouse_id`) VALUES
('工业扳手', '五金工具', 38.00, 26, '把', 1),
('安全手套', '劳保用品', 8.50, 120, '双', 1),
('标签打印纸', '办公耗材', 22.00, 8, '卷', 2),
('塑料周转箱', '仓储用品', 55.00, 14, '个', 2);
