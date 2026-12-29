-- =============================================================
--  连锁药店运营管理系统 数据库初始化脚本
--  数据库: pharmacy_db  字符集: utf8mb4
--  适用: MySQL 5.7 / 8.0
--  说明: 先创建数据库, 再执行本脚本; 示例账号密码见文件末尾
-- =============================================================

CREATE DATABASE IF NOT EXISTS `pharmacy_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `pharmacy_db`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -------------------------------------------------------------
-- 1. 用户表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username`    VARCHAR(50)  NOT NULL COMMENT '登录账号',
  `password`    VARCHAR(100) NOT NULL COMMENT '密码(MD5)',
  `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
  `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `role_id`     BIGINT       DEFAULT NULL COMMENT '角色ID',
  `store_id`    BIGINT       DEFAULT NULL COMMENT '所属门店ID',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态 1启用 0禁用',
  `create_time` DATETIME     DEFAULT NULL COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT NULL COMMENT '更新时间',
  `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0未删 1已删',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- -------------------------------------------------------------
-- 2. 角色表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_name`   VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_key`    VARCHAR(50) NOT NULL COMMENT '角色标识 admin/manager/staff',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `status`      TINYINT     DEFAULT 1 COMMENT '状态 1启用 0禁用',
  `create_time` DATETIME    DEFAULT NULL,
  `update_time` DATETIME    DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- -------------------------------------------------------------
-- 3. 菜单表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id`         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id`  BIGINT      DEFAULT 0 COMMENT '父菜单ID',
  `menu_name`  VARCHAR(50) NOT NULL COMMENT '菜单名称',
  `path`       VARCHAR(100) DEFAULT NULL COMMENT '路由地址',
  `component`  VARCHAR(100) DEFAULT NULL COMMENT '组件路径',
  `icon`       VARCHAR(50)  DEFAULT NULL COMMENT '图标',
  `menu_type`  CHAR(1)      DEFAULT 'C' COMMENT '类型 M目录 C菜单 F按钮',
  `perms`      VARCHAR(100) DEFAULT NULL COMMENT '权限标识',
  `sort`       INT          DEFAULT 0 COMMENT '排序',
  `visible`    TINYINT      DEFAULT 1 COMMENT '是否显示 1显示 0隐藏',
  `create_time` DATETIME    DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- -------------------------------------------------------------
-- 4. 角色-菜单关联表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- -------------------------------------------------------------
-- 5. 门店表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sys_store`;
CREATE TABLE `sys_store` (
  `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `store_name`  VARCHAR(100) NOT NULL COMMENT '门店名称',
  `store_code`  VARCHAR(50)  NOT NULL COMMENT '门店编码',
  `address`     VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
  `manager`     VARCHAR(50)  DEFAULT NULL COMMENT '店长',
  `store_type`  TINYINT      DEFAULT 1 COMMENT '类型 1门店 2总仓库',
  `status`      TINYINT      DEFAULT 1 COMMENT '状态 1营业 0停业',
  `create_time` DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_store_code` (`store_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店表';

-- -------------------------------------------------------------
-- 6. 药品分类表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `drug_category`;
CREATE TABLE `drug_category` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id`     BIGINT      DEFAULT 0 COMMENT '父分类ID',
  `description`   VARCHAR(255) DEFAULT NULL COMMENT '描述',
  `sort`          INT         DEFAULT 0 COMMENT '排序',
  `create_time`   DATETIME    DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品分类表';

-- -------------------------------------------------------------
-- 7. 供应商表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `supplier_name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
  `contact`       VARCHAR(50)  DEFAULT NULL COMMENT '联系人',
  `phone`         VARCHAR(20)  DEFAULT NULL COMMENT '电话',
  `address`       VARCHAR(255) DEFAULT NULL COMMENT '地址',
  `status`        TINYINT      DEFAULT 1 COMMENT '状态 1合作 0停用',
  `create_time`   DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- -------------------------------------------------------------
-- 8. 药品表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `drug`;
CREATE TABLE `drug` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `drug_code`       VARCHAR(50)   NOT NULL COMMENT '药品编码',
  `drug_name`       VARCHAR(100)  NOT NULL COMMENT '药品名称',
  `category_id`     BIGINT        DEFAULT NULL COMMENT '分类ID',
  `supplier_id`     BIGINT        DEFAULT NULL COMMENT '供应商ID',
  `spec`            VARCHAR(50)   DEFAULT NULL COMMENT '规格',
  `unit`            VARCHAR(20)   DEFAULT NULL COMMENT '单位',
  `manufacturer`    VARCHAR(100)  DEFAULT NULL COMMENT '生产厂家',
  `approval_number` VARCHAR(100)  DEFAULT NULL COMMENT '批准文号',
  `barcode`         VARCHAR(50)   DEFAULT NULL COMMENT '条形码',
  `purchase_price`  DECIMAL(10,2) DEFAULT 0 COMMENT '进货价',
  `sale_price`      DECIMAL(10,2) DEFAULT 0 COMMENT '零售价',
  `shelf_life`      INT           DEFAULT 0 COMMENT '有效期(月)',
  `status`          TINYINT       DEFAULT 1 COMMENT '状态 1在售 0下架',
  `description`     VARCHAR(500)  DEFAULT NULL COMMENT '说明',
  `create_time`     DATETIME      DEFAULT NULL,
  `update_time`     DATETIME      DEFAULT NULL,
  `deleted`         TINYINT       DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_drug_code` (`drug_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品档案表';

-- -------------------------------------------------------------
-- 9. 库存表(按门店+批号)
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `stock`;
CREATE TABLE `stock` (
  `id`               BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `drug_id`          BIGINT NOT NULL COMMENT '药品ID',
  `store_id`         BIGINT NOT NULL COMMENT '门店ID',
  `batch_no`         VARCHAR(50) DEFAULT NULL COMMENT '批号',
  `quantity`         INT     DEFAULT 0 COMMENT '库存数量',
  `warning_quantity` INT     DEFAULT 0 COMMENT '库存预警值',
  `production_date`  DATE    DEFAULT NULL COMMENT '生产日期',
  `expiry_date`      DATE    DEFAULT NULL COMMENT '有效期至',
  `update_time`      DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_drug` (`drug_id`),
  KEY `idx_store` (`store_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- -------------------------------------------------------------
-- 10. 入库记录表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `stock_in`;
CREATE TABLE `stock_in` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `in_no`           VARCHAR(50)   DEFAULT NULL COMMENT '入库单号',
  `drug_id`         BIGINT        DEFAULT NULL COMMENT '药品ID',
  `store_id`        BIGINT        DEFAULT NULL COMMENT '门店ID',
  `batch_no`        VARCHAR(50)   DEFAULT NULL COMMENT '批号',
  `quantity`        INT           DEFAULT 0 COMMENT '入库数量',
  `purchase_price`  DECIMAL(10,2) DEFAULT 0 COMMENT '入库单价',
  `production_date` DATE          DEFAULT NULL COMMENT '生产日期',
  `expiry_date`     DATE          DEFAULT NULL COMMENT '有效期至',
  `operator_id`     BIGINT        DEFAULT NULL COMMENT '操作人ID',
  `create_time`     DATETIME      DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_drug` (`drug_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入库记录表';

-- -------------------------------------------------------------
-- 11. 采购单表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `purchase_order`;
CREATE TABLE `purchase_order` (
  `id`           BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no`     VARCHAR(50)   NOT NULL COMMENT '采购单号',
  `supplier_id`  BIGINT        DEFAULT NULL COMMENT '供应商ID',
  `store_id`     BIGINT        DEFAULT NULL COMMENT '收货门店ID',
  `total_amount` DECIMAL(12,2) DEFAULT 0 COMMENT '总金额',
  `status`       TINYINT       DEFAULT 0 COMMENT '状态 0待审核 1已审核 2已入库 3已取消',
  `remark`       VARCHAR(255)  DEFAULT NULL COMMENT '备注',
  `create_by`    BIGINT        DEFAULT NULL COMMENT '创建人ID',
  `create_time`  DATETIME      DEFAULT NULL,
  `update_time`  DATETIME      DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购单表';

-- -------------------------------------------------------------
-- 12. 采购明细表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `purchase_order_item`;
CREATE TABLE `purchase_order_item` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id`       BIGINT        NOT NULL COMMENT '采购单ID',
  `drug_id`        BIGINT        NOT NULL COMMENT '药品ID',
  `quantity`       INT           DEFAULT 0 COMMENT '数量',
  `purchase_price` DECIMAL(10,2) DEFAULT 0 COMMENT '采购单价',
  `amount`         DECIMAL(12,2) DEFAULT 0 COMMENT '金额',
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购明细表';

-- -------------------------------------------------------------
-- 13. 销售单表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sale_order`;
CREATE TABLE `sale_order` (
  `id`              BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no`        VARCHAR(50)   NOT NULL COMMENT '销售单号',
  `store_id`        BIGINT        DEFAULT NULL COMMENT '门店ID',
  `member_id`       BIGINT        DEFAULT NULL COMMENT '会员ID',
  `total_amount`    DECIMAL(12,2) DEFAULT 0 COMMENT '应收金额',
  `discount_amount` DECIMAL(12,2) DEFAULT 0 COMMENT '折扣金额',
  `pay_amount`      DECIMAL(12,2) DEFAULT 0 COMMENT '实收金额',
  `payment_method`  VARCHAR(20)   DEFAULT NULL COMMENT '支付方式 现金/微信/支付宝/银行卡',
  `operator_id`     BIGINT        DEFAULT NULL COMMENT '收银员ID',
  `create_time`     DATETIME      DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sale_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售单表';

-- -------------------------------------------------------------
-- 14. 销售明细表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `sale_order_item`;
CREATE TABLE `sale_order_item` (
  `id`         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id`   BIGINT        NOT NULL COMMENT '销售单ID',
  `drug_id`    BIGINT        NOT NULL COMMENT '药品ID',
  `quantity`   INT           DEFAULT 0 COMMENT '数量',
  `sale_price` DECIMAL(10,2) DEFAULT 0 COMMENT '销售单价',
  `amount`     DECIMAL(12,2) DEFAULT 0 COMMENT '金额',
  PRIMARY KEY (`id`),
  KEY `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售明细表';

-- -------------------------------------------------------------
-- 15. 会员表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `member`;
CREATE TABLE `member` (
  `id`                BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
  `member_no`         VARCHAR(50)   NOT NULL COMMENT '会员卡号',
  `name`              VARCHAR(50)   NOT NULL COMMENT '姓名',
  `phone`             VARCHAR(20)   DEFAULT NULL COMMENT '手机号',
  `gender`            TINYINT       DEFAULT 0 COMMENT '性别 0未知 1男 2女',
  `birthday`          DATE          DEFAULT NULL COMMENT '生日',
  `points`            INT           DEFAULT 0 COMMENT '积分',
  `total_consumption` DECIMAL(12,2) DEFAULT 0 COMMENT '累计消费',
  `level`             VARCHAR(20)   DEFAULT '普通会员' COMMENT '会员等级',
  `status`            TINYINT       DEFAULT 1 COMMENT '状态 1正常 0停用',
  `create_time`       DATETIME      DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_no` (`member_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员表';

-- -------------------------------------------------------------
-- 16. 会员积分流水表
-- -------------------------------------------------------------
DROP TABLE IF EXISTS `member_points_log`;
CREATE TABLE `member_points_log` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `member_id`    BIGINT       DEFAULT NULL COMMENT '会员ID',
  `change_points` INT         DEFAULT 0 COMMENT '积分变动(正加负减)',
  `type`         TINYINT      DEFAULT 0 COMMENT '类型 0增加 1扣减',
  `description`  VARCHAR(255) DEFAULT NULL COMMENT '说明',
  `create_time`  DATETIME     DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员积分流水表';

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================
-- 示例数据
-- =============================================================

-- 角色
INSERT INTO `sys_role` (`id`,`role_name`,`role_key`,`description`,`status`,`create_time`) VALUES
(1,'超级管理员','admin','系统最高权限',1,NOW()),
(2,'店长','manager','门店管理权限',1,NOW()),
(3,'店员','staff','收银与库存查询',1,NOW());

-- 菜单 (id 固定, 便于角色授权)
INSERT INTO `sys_menu` (`id`,`parent_id`,`menu_name`,`path`,`component`,`icon`,`menu_type`,`perms`,`sort`,`visible`,`create_time`) VALUES
(1, 0,'首页','/dashboard','dashboard/index','HomeFilled','C','',1,1,NOW()),
(2, 0,'系统管理','/system','','Setting','M','',2,1,NOW()),
(3, 2,'用户管理','/system/user','system/user/index','User','C','system:user',1,1,NOW()),
(4, 2,'角色管理','/system/role','system/role/index','Avatar','C','system:role',2,1,NOW()),
(5, 2,'门店管理','/system/store','system/store/index','Shop','C','system:store',3,1,NOW()),
(6, 2,'菜单管理','/system/menu','system/menu/index','Menu','C','system:menu',4,1,NOW()),
(7, 0,'药品管理','/drug','','Goods','M','',3,1,NOW()),
(8, 7,'药品分类','/drug/category','drug/category/index','Files','C','drug:category',1,1,NOW()),
(9, 7,'药品档案','/drug/info','drug/info/index','Box','C','drug:info',2,1,NOW()),
(10,7,'供应商管理','/drug/supplier','drug/supplier/index','OfficeBuilding','C','drug:supplier',3,1,NOW()),
(11,0,'库存管理','/stock','','Coin','M','',4,1,NOW()),
(12,11,'库存查询','/stock/list','stock/list/index','List','C','stock:list',1,1,NOW()),
(13,11,'采购管理','/stock/purchase','stock/purchase/index','ShoppingCart','C','stock:purchase',2,1,NOW()),
(14,11,'入库记录','/stock/stockin','stock/stockin/index','Download','C','stock:stockin',3,1,NOW()),
(15,0,'销售管理','/sale','','Sell','M','',5,1,NOW()),
(16,15,'销售收银','/sale/pos','sale/pos/index','Monitor','C','sale:pos',1,1,NOW()),
(17,15,'销售记录','/sale/order','sale/order/index','Tickets','C','sale:order',2,1,NOW()),
(18,15,'会员管理','/sale/member','sale/member/index','UserFilled','C','sale:member',3,1,NOW());

-- 角色-菜单: 管理员全部
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),
-- 店长: 除系统管理外全部(采购由仓管员负责, 店长不参与采购)
(2,1),(2,7),(2,8),(2,9),(2,11),(2,12),(2,15),(2,16),(2,17),(2,18),
-- 店员: 首页 + 库存查询 + 销售
(3,1),(3,11),(3,12),(3,15),(3,16),(3,17),(3,18);

-- 门店
INSERT INTO `sys_store` (`id`,`store_name`,`store_code`,`address`,`phone`,`manager`,`status`,`create_time`) VALUES
(1,'人民路总店','S001','幸福市人民路88号','010-88880001','张伟',1,NOW()),
(2,'高新区旗舰店','S002','幸福市高新区科技大道66号','010-88880002','李娜',1,NOW()),
(3,'滨江路分店','S003','幸福市滨江路122号','010-88880003','王强',1,NOW());

-- 用户 (密码: admin123 / 123456, MD5)
INSERT INTO `sys_user` (`id`,`username`,`password`,`real_name`,`phone`,`email`,`role_id`,`store_id`,`status`,`create_time`) VALUES
(1,'admin','0192023a7bbd73250516f069df18b500','系统管理员','13800000001','admin@pharmacy.com',1,NULL,1,NOW()),
(2,'manager','e10adc3949ba59abbe56e057f20f883e','张伟','13800000002','manager@pharmacy.com',2,1,1,NOW()),
(3,'staff','e10adc3949ba59abbe56e057f20f883e','刘芳','13800000003','staff@pharmacy.com',3,1,1,NOW());

-- 药品分类
INSERT INTO `drug_category` (`id`,`category_name`,`parent_id`,`description`,`sort`,`create_time`) VALUES
(1,'解热镇痛类',0,'退烧止痛药品',1,NOW()),
(2,'抗生素类',0,'抗感染药品',2,NOW()),
(3,'心脑血管类',0,'降压降脂等',3,NOW()),
(4,'消化系统类',0,'肠胃用药',4,NOW()),
(5,'维生素与营养类',0,'维生素、钙剂',5,NOW()),
(6,'呼吸系统类',0,'感冒咳嗽用药',6,NOW()),
(7,'外用药类',0,'外用制剂',7,NOW());

-- 供应商
INSERT INTO `supplier` (`id`,`supplier_name`,`contact`,`phone`,`address`,`status`,`create_time`) VALUES
(1,'华康医药有限公司','赵经理','010-66660001','幸福市医药产业园A区',1,NOW()),
(2,'康泰药业集团','钱主管','010-66660002','幸福市开发区康泰路1号',1,NOW()),
(3,'九州通医药股份','孙经理','010-66660003','幸福市物流园九州通大厦',1,NOW());

-- 药品
INSERT INTO `drug` (`id`,`drug_code`,`drug_name`,`category_id`,`supplier_id`,`spec`,`unit`,`manufacturer`,`approval_number`,`barcode`,`purchase_price`,`sale_price`,`shelf_life`,`status`,`description`,`create_time`) VALUES
(1,'YP0001','布洛芬缓释胶囊',1,1,'0.3g*20粒','盒','华康制药','国药准字H20013017','6901234500011',12.50,18.00,36,1,'解热镇痛',NOW()),
(2,'YP0002','对乙酰氨基酚片',1,2,'0.5g*12片','盒','康泰药业','国药准字H31020837','6901234500028',5.00,9.50,24,1,'退烧止痛',NOW()),
(3,'YP0003','阿莫西林胶囊',2,2,'0.25g*24粒','盒','康泰药业','国药准字H20013464','6901234500035',8.80,15.00,24,1,'广谱抗生素',NOW()),
(4,'YP0004','头孢克肟分散片',2,1,'0.1g*12片','盒','华康制药','国药准字H20060605','6901234500042',15.00,26.00,24,1,'第三代头孢',NOW()),
(5,'YP0005','苯磺酸氨氯地平片',3,3,'5mg*14片','盒','九州通药业','国药准字H20054822','6901234500059',6.00,12.80,36,1,'降压药',NOW()),
(6,'YP0006','阿托伐他汀钙片',3,3,'20mg*7片','盒','九州通药业','国药准字H20093819','6901234500066',20.00,32.00,36,1,'降脂药',NOW()),
(7,'YP0007','奥美拉唑肠溶胶囊',4,1,'20mg*14粒','盒','华康制药','国药准字H20033444','6901234500073',10.00,19.00,24,1,'胃药',NOW()),
(8,'YP0008','蒙脱石散',4,2,'3g*10袋','盒','康泰药业','国药准字H20000690','6901234500080',8.00,15.50,24,1,'止泻',NOW()),
(9,'YP0009','维生素C片',5,3,'0.1g*100片','瓶','九州通药业','国药准字H20043232','6901234500097',3.00,6.50,24,1,'补充维C',NOW()),
(10,'YP0010','碳酸钙D3片',5,3,'60片','瓶','九州通药业','国药准字H10950029','6901234500103',18.00,29.00,24,1,'补钙',NOW()),
(11,'YP0011','复方氨酚烷胺片',6,2,'12片','盒','康泰药业','国药准字H22025310','6901234500110',6.00,11.00,24,1,'感冒药',NOW()),
(12,'YP0012','藿香正气水',6,1,'10ml*10支','盒','华康制药','国药准字Z13020824','6901234500127',7.00,12.00,36,1,'解表化湿',NOW());

-- 库存
INSERT INTO `stock` (`id`,`drug_id`,`store_id`,`batch_no`,`quantity`,`warning_quantity`,`production_date`,`expiry_date`,`update_time`) VALUES
(1,1,1,'B20240101',120,20,'2024-01-10','2027-01-09',NOW()),
(2,2,1,'B20240201',80,20,'2024-02-10','2026-02-09',NOW()),
(3,3,1,'B20240301',15,20,'2024-03-10','2026-03-09',NOW()),
(4,4,1,'B20240302',60,20,'2024-03-15','2026-03-14',NOW()),
(5,5,1,'B20240102',200,30,'2024-01-20','2027-01-19',NOW()),
(6,6,1,'B20240103',90,30,'2024-01-25','2027-01-24',NOW()),
(7,7,1,'B20240401',50,15,'2024-04-01','2026-03-31',NOW()),
(8,8,1,'B20240402',40,15,'2024-04-05','2026-04-04',NOW()),
(9,9,1,'B20240501',300,50,'2024-05-01','2026-04-30',NOW()),
(10,10,1,'B20240502',100,30,'2024-05-10','2026-05-09',NOW()),
(11,11,1,'B20240601',10,20,'2024-06-01','2026-05-31',NOW()),
(12,12,1,'B20240602',150,30,'2024-06-10','2027-06-09',NOW()),
(13,1,2,'B20240101',60,20,'2024-01-10','2027-01-09',NOW()),
(14,5,2,'B20240102',100,30,'2024-01-20','2027-01-19',NOW()),
(15,9,2,'B20240501',150,50,'2024-05-01','2026-04-30',NOW()),
(16,3,3,'B20240301',8,20,'2024-03-10','2026-03-09',NOW());

-- 会员
INSERT INTO `member` (`id`,`member_no`,`name`,`phone`,`gender`,`birthday`,`points`,`total_consumption`,`level`,`status`,`create_time`) VALUES
(1,'M0001','陈晨','13900000001',1,'1990-05-12',320,1580.00,'黄金会员',1,NOW()),
(2,'M0002','林芳','13900000002',2,'1988-11-03',150,720.50,'白银会员',1,NOW()),
(3,'M0003','周杰','13900000003',1,'1995-02-20',80,350.00,'普通会员',1,NOW()),
(4,'M0004','吴敏','13900000004',2,'1992-08-15',0,0.00,'普通会员',1,NOW()),
(5,'M0005','郑浩','13900000005',1,'1985-12-01',520,2680.00,'钻石会员',1,NOW());

-- 示例采购单
INSERT INTO `purchase_order` (`id`,`order_no`,`supplier_id`,`store_id`,`total_amount`,`status`,`remark`,`create_by`,`create_time`) VALUES
(1,'CG20240701001',1,1,2500.00,1,'日常补货',1,'2024-07-01 09:30:00'),
(2,'CG20240702002',3,2,1800.00,0,'维生素补充',1,'2024-07-02 10:00:00');

INSERT INTO `purchase_order_item` (`id`,`order_id`,`drug_id`,`quantity`,`purchase_price`,`amount`) VALUES
(1,1,1,100,12.50,1250.00),
(2,1,4,50,15.00,750.00),
(3,1,7,50,10.00,500.00),
(4,2,9,300,3.00,900.00),
(5,2,10,50,18.00,900.00);

-- 示例销售单
INSERT INTO `sale_order` (`id`,`order_no`,`store_id`,`member_id`,`total_amount`,`discount_amount`,`pay_amount`,`payment_method`,`operator_id`,`create_time`) VALUES
(1,'XS20240701001',1,1,50.00,0.00,50.00,'微信',3,'2024-07-01 14:20:00'),
(2,'XS20240701002',1,2,27.00,0.00,27.00,'现金',3,'2024-07-01 15:30:00'),
(3,'XS20240702003',2,NULL,38.00,0.00,38.00,'支付宝',2,'2024-07-02 11:10:00');

INSERT INTO `sale_order_item` (`id`,`order_id`,`drug_id`,`quantity`,`sale_price`,`amount`) VALUES
(1,1,1,1,18.00,18.00),
(2,1,3,2,15.00,30.00),
(3,1,9,1,2.00,2.00),
(4,2,2,1,9.50,9.50),
(5,2,7,1,17.50,17.50),
(6,3,5,1,12.80,12.80),
(7,3,6,1,25.20,25.20);

-- =============================================================
-- 示例账号
--   账号       密码        角色
--   admin      admin123   超级管理员
--   manager    123456     店长
--   staff      123456     店员
-- =============================================================

-- =============================================================
-- v2 扩展：采购计划 / 药品出库 / 配送调拨 / 财务 / 会员活动 / 系统参数 / 操作日志
-- =============================================================

-- 17. 系统参数配置
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `config_key` VARCHAR(100) NOT NULL COMMENT '参数键',
  `config_name` VARCHAR(100) DEFAULT NULL COMMENT '参数名称',
  `config_value` VARCHAR(500) DEFAULT NULL COMMENT '参数值',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统参数表';

-- 18. 操作日志
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
  `operation` VARCHAR(100) DEFAULT NULL COMMENT '操作描述',
  `method` VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
  `params` TEXT COMMENT '请求参数',
  `ip` VARCHAR(50) DEFAULT NULL,
  `status` TINYINT DEFAULT 1 COMMENT '1成功 0失败',
  `cost_time` BIGINT DEFAULT 0 COMMENT '耗时(ms)',
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 19. 采购计划
DROP TABLE IF EXISTS `purchase_plan`;
CREATE TABLE `purchase_plan` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `plan_no` VARCHAR(50) NOT NULL COMMENT '计划单号',
  `supplier_id` BIGINT DEFAULT NULL,
  `store_id` BIGINT DEFAULT NULL,
  `plan_date` DATE DEFAULT NULL COMMENT '计划日期',
  `status` TINYINT DEFAULT 0 COMMENT '0草稿 1已提交 2已转采购单 3已取消',
  `remark` VARCHAR(255) DEFAULT NULL,
  `create_by` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plan_no` (`plan_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购计划表';

-- 20. 采购计划明细
DROP TABLE IF EXISTS `purchase_plan_item`;
CREATE TABLE `purchase_plan_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `plan_id` BIGINT NOT NULL,
  `drug_id` BIGINT NOT NULL,
  `quantity` INT DEFAULT 0,
  `remark` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_plan` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购计划明细表';

-- 21. 药品出库记录
DROP TABLE IF EXISTS `stock_out`;
CREATE TABLE `stock_out` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `out_no` VARCHAR(50) DEFAULT NULL COMMENT '出库单号',
  `drug_id` BIGINT DEFAULT NULL,
  `store_id` BIGINT DEFAULT NULL,
  `batch_no` VARCHAR(50) DEFAULT NULL,
  `quantity` INT DEFAULT 0,
  `out_type` TINYINT DEFAULT 3 COMMENT '1销售 2调拨 3其他/报损',
  `ref_no` VARCHAR(50) DEFAULT NULL COMMENT '关联单号',
  `operator_id` BIGINT DEFAULT NULL,
  `remark` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品出库记录表';

-- 22. 配送/调拨单
DROP TABLE IF EXISTS `delivery_order`;
CREATE TABLE `delivery_order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_no` VARCHAR(50) NOT NULL COMMENT '单号',
  `type` TINYINT DEFAULT 1 COMMENT '1库存调拨 2配送',
  `from_store_id` BIGINT DEFAULT NULL COMMENT '来源门店',
  `to_store_id` BIGINT DEFAULT NULL COMMENT '目标门店',
  `drug_id` BIGINT DEFAULT NULL,
  `batch_no` VARCHAR(50) DEFAULT NULL,
  `quantity` INT DEFAULT 0,
  `status` TINYINT DEFAULT 0 COMMENT '0计划 1已出库 2已收货 3已取消',
  `plan_date` DATE DEFAULT NULL,
  `out_time` DATETIME DEFAULT NULL,
  `receive_time` DATETIME DEFAULT NULL,
  `create_by` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  `remark` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_delivery_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送调拨单表';

-- 23. 收付款记录
DROP TABLE IF EXISTS `payment_record`;
CREATE TABLE `payment_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `payment_no` VARCHAR(50) DEFAULT NULL COMMENT '收付款单号',
  `type` TINYINT DEFAULT 2 COMMENT '1付款(采购) 2收款(销售)',
  `biz_type` TINYINT DEFAULT 2 COMMENT '1采购单 2销售单',
  `biz_id` BIGINT DEFAULT NULL,
  `biz_no` VARCHAR(50) DEFAULT NULL COMMENT '关联单号',
  `amount` DECIMAL(12,2) DEFAULT 0,
  `pay_method` VARCHAR(20) DEFAULT NULL,
  `status` TINYINT DEFAULT 1,
  `remark` VARCHAR(255) DEFAULT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收付款记录表';

-- 24. 会员优惠活动
DROP TABLE IF EXISTS `member_activity`;
CREATE TABLE `member_activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `activity_name` VARCHAR(100) NOT NULL,
  `type` TINYINT DEFAULT 1 COMMENT '1折扣 2满减 3积分翻倍',
  `threshold_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '门槛金额',
  `discount_value` DECIMAL(10,2) DEFAULT 0 COMMENT '折扣值(折:0.9 满减:金额)',
  `start_date` DATE DEFAULT NULL,
  `end_date` DATE DEFAULT NULL,
  `status` TINYINT DEFAULT 1,
  `description` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员优惠活动表';

-- ---------------- 新增菜单 ----------------
INSERT INTO `sys_menu` (`id`,`parent_id`,`menu_name`,`path`,`component`,`icon`,`menu_type`,`perms`,`sort`,`visible`,`create_time`) VALUES
(19,2,'系统参数','/system/config','system/config/index','Tools','C','system:config',5,1,NOW()),
(20,2,'操作日志','/system/log','system/log/index','Document','C','system:log',6,1,NOW()),
(21,2,'数据备份','/system/backup','system/backup/index','Refresh','C','system:backup',7,1,NOW()),
(22,11,'采购计划','/stock/purchaseplan','stock/purchaseplan/index','Calendar','C','stock:purchaseplan',4,1,NOW()),
(23,11,'药品出库','/stock/stockout','stock/stockout/index','Upload','C','stock:stockout',5,1,NOW()),
(24,0,'配送管理','/delivery','','Van','M','',6,1,NOW()),
(25,24,'库存调拨','/delivery/transfer','delivery/transfer/index','Switch','C','delivery:transfer',1,1,NOW()),
(26,24,'配送管理','/delivery/order','delivery/order/index','Truck','C','delivery:order',2,1,NOW()),
(27,0,'财务管理','/finance','','Wallet','M','',7,1,NOW()),
(28,27,'收付款管理','/finance/payment','finance/payment/index','Money','C','finance:payment',1,1,NOW()),
(29,27,'财务报表','/finance/report','finance/report/index','DataLine','C','finance:report',2,1,NOW()),
(30,15,'优惠活动','/sale/activity','sale/activity/index','Present','C','sale:activity',4,1,NOW());

-- ---------------- 角色授权 ----------------
-- 管理员: 全部
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES
(1,19),(1,20),(1,21),(1,22),(1,23),(1,24),(1,25),(1,26),(1,27),(1,28),(1,29),(1,30),
-- 店长: 不含系统管理, 不含采购计划(采购归仓管员)
(2,23),(2,24),(2,25),(2,26),(2,27),(2,28),(2,29),(2,30);

-- ---------------- 示例数据 ----------------
INSERT INTO `sys_config` (`config_key`,`config_name`,`config_value`,`remark`,`create_time`) VALUES
('system.name','系统名称','连锁药店运营管理系统','',NOW()),
('stock.warning.default','默认库存预警值','10','',NOW()),
('member.points.ratio','积分比例(元/分)','1','',NOW());

INSERT INTO `member_activity` (`activity_name`,`type`,`threshold_amount`,`discount_value`,`start_date`,`end_date`,`status`,`description`,`create_time`) VALUES
('新会员首单满减','2',100.00,10.00,'2026-01-01','2026-12-31',1,'满100元减10元',NOW()),
('会员日全场9折','1',0.00,0.90,'2026-01-01','2026-12-31',1,'全场9折',NOW());

-- =============================================================
-- v3 扩展：销售退货 / 库存盘点 / 配送在途跟踪 / 费用报销 / 会员健康档案
-- =============================================================

-- 25. 销售退货单
DROP TABLE IF EXISTS `sale_return`;
CREATE TABLE `sale_return` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `return_no` VARCHAR(50) NOT NULL COMMENT '退货单号',
  `order_id` BIGINT DEFAULT NULL COMMENT '原销售单ID',
  `order_no` VARCHAR(50) DEFAULT NULL COMMENT '原销售单号',
  `store_id` BIGINT DEFAULT NULL,
  `member_id` BIGINT DEFAULT NULL,
  `total_amount` DECIMAL(12,2) DEFAULT 0 COMMENT '退货金额',
  `reason` VARCHAR(255) DEFAULT NULL COMMENT '退货原因',
  `operator_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_return_no` (`return_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货单表';

-- 26. 销售退货明细
DROP TABLE IF EXISTS `sale_return_item`;
CREATE TABLE `sale_return_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `return_id` BIGINT NOT NULL,
  `drug_id` BIGINT DEFAULT NULL,
  `batch_no` VARCHAR(50) DEFAULT NULL,
  `quantity` INT DEFAULT 0,
  `sale_price` DECIMAL(10,2) DEFAULT 0,
  `amount` DECIMAL(12,2) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `idx_return` (`return_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货明细表';

-- 27. 库存盘点单
DROP TABLE IF EXISTS `stock_check`;
CREATE TABLE `stock_check` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `check_no` VARCHAR(50) NOT NULL COMMENT '盘点单号',
  `store_id` BIGINT DEFAULT NULL,
  `check_date` DATE DEFAULT NULL,
  `status` TINYINT DEFAULT 0 COMMENT '0盘点中 1已确认 2已取消',
  `remark` VARCHAR(255) DEFAULT NULL,
  `create_by` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  `confirm_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_check_no` (`check_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点单表';

-- 28. 库存盘点明细
DROP TABLE IF EXISTS `stock_check_item`;
CREATE TABLE `stock_check_item` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `check_id` BIGINT NOT NULL,
  `stock_id` BIGINT DEFAULT NULL,
  `drug_id` BIGINT DEFAULT NULL,
  `batch_no` VARCHAR(50) DEFAULT NULL,
  `system_qty` INT DEFAULT 0 COMMENT '系统库存',
  `actual_qty` INT DEFAULT 0 COMMENT '实盘数量',
  `diff_qty` INT DEFAULT 0 COMMENT '差异数量',
  `remark` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_check` (`check_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存盘点明细表';

-- 29. 配送在途轨迹
DROP TABLE IF EXISTS `delivery_track`;
CREATE TABLE `delivery_track` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `delivery_id` BIGINT NOT NULL COMMENT '配送/调拨单ID',
  `status` TINYINT DEFAULT 1 COMMENT '1已出库 2运输中 3已送达 4已收货',
  `location` VARCHAR(100) DEFAULT NULL COMMENT '位置',
  `description` VARCHAR(255) DEFAULT NULL COMMENT '说明',
  `operator_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_delivery` (`delivery_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送在途轨迹表';

-- 30. 费用报销
DROP TABLE IF EXISTS `expense_record`;
CREATE TABLE `expense_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `expense_no` VARCHAR(50) DEFAULT NULL COMMENT '报销单号',
  `expense_type` VARCHAR(20) DEFAULT NULL COMMENT '房租/水电/差旅/办公/其他',
  `store_id` BIGINT DEFAULT NULL,
  `amount` DECIMAL(12,2) DEFAULT 0,
  `expense_date` DATE DEFAULT NULL,
  `description` VARCHAR(255) DEFAULT NULL,
  `status` TINYINT DEFAULT 0 COMMENT '0待审批 1已批准 2已驳回 3已支付',
  `approve_by` BIGINT DEFAULT NULL,
  `approve_time` DATETIME DEFAULT NULL,
  `operator_id` BIGINT DEFAULT NULL,
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_expense_no` (`expense_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用报销表';

-- 31. 会员健康档案
DROP TABLE IF EXISTS `member_health`;
CREATE TABLE `member_health` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `member_id` BIGINT NOT NULL,
  `height` DECIMAL(5,1) DEFAULT NULL COMMENT '身高cm',
  `weight` DECIMAL(5,1) DEFAULT NULL COMMENT '体重kg',
  `blood_type` VARCHAR(10) DEFAULT NULL COMMENT '血型',
  `allergy` VARCHAR(255) DEFAULT NULL COMMENT '过敏史',
  `chronic_disease` VARCHAR(255) DEFAULT NULL COMMENT '慢性病史',
  `medication_history` VARCHAR(500) DEFAULT NULL COMMENT '用药史',
  `note` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `record_date` DATE DEFAULT NULL COMMENT '记录日期',
  `create_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员健康档案表';

-- ---------------- v3 新增菜单 ----------------
INSERT INTO `sys_menu` (`id`,`parent_id`,`menu_name`,`path`,`component`,`icon`,`menu_type`,`perms`,`sort`,`visible`,`create_time`) VALUES
(31,15,'销售退货','/sale/return','sale/return/index','RefreshLeft','C','sale:return',5,1,NOW()),
(32,11,'库存盘点','/stock/check','stock/check/index','DocumentChecked','C','stock:check',6,1,NOW()),
(33,27,'费用报销','/finance/expense','finance/expense/index','PriceTag','C','finance:expense',3,1,NOW());

INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES
(1,31),(1,32),(1,33),
(2,31),(2,32),(2,33),
(3,31);

-- ---------------- v3 示例数据 ----------------
INSERT INTO `expense_record` (`expense_no`,`expense_type`,`store_id`,`amount`,`expense_date`,`description`,`status`,`operator_id`,`create_time`) VALUES
('BX20260101001','水电',1,860.00,'2026-01-05','1月水电费',1,1,'2026-01-05 10:00:00'),
('BX20260101002','办公',1,320.00,'2026-01-08','办公用品采购',0,1,'2026-01-08 09:30:00');

INSERT INTO `member_health` (`member_id`,`height`,`weight`,`blood_type`,`allergy`,`chronic_disease`,`medication_history`,`note`,`record_date`,`create_time`) VALUES
(1,175.0,70.0,'A','青霉素过敏','高血压','长期服用氨氯地平','血压控制良好','2026-01-10',NOW()),
(2,162.0,52.0,'O',NULL,'无','无','','2026-01-12',NOW());

-- =============================================================
-- v4 扩展: 总仓库 + 仓管员角色 + 仓储管理菜单
-- =============================================================

-- 仓管员角色
INSERT INTO `sys_role` (`id`,`role_name`,`role_key`,`description`,`status`,`create_time`) VALUES
(4,'仓管员','warehouse','总仓库入库/出库/调拨/盘点',1,NOW());

-- 总仓库 (store_type=2)
INSERT INTO `sys_store` (`id`,`store_name`,`store_code`,`address`,`phone`,`manager`,`store_type`,`status`,`create_time`) VALUES
(4,'总仓库','W001','幸福市物流园仓储中心A库','010-88880100','赵德海',2,1,NOW());

-- 仓管员账号 warehouse / 123456
INSERT INTO `sys_user` (`username`,`password`,`real_name`,`phone`,`email`,`role_id`,`store_id`,`status`,`create_time`) VALUES
('warehouse','e10adc3949ba59abbe56e057f20f883e','赵德海','13800000004','warehouse@pharmacy.com',4,4,1,NOW());

-- 仓储管理菜单
INSERT INTO `sys_menu` (`id`,`parent_id`,`menu_name`,`path`,`component`,`icon`,`menu_type`,`perms`,`sort`,`visible`,`create_time`) VALUES
(34,0,'仓储管理','/warehouse','','House','M','',8,1,NOW()),
(35,34,'仓库库存','/warehouse/stock','warehouse/stock/index','Box','C','warehouse:stock',1,1,NOW()),
(36,34,'仓库发货','/warehouse/outbound','warehouse/outbound/index','Van','C','warehouse:outbound',2,1,NOW());

-- 仓管员: 首页 + 药品分类/档案 + 供应商 + 库存(查询/采购/入库/盘点) + 调拨/配送 + 仓储管理
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES
(1,34),(1,35),(1,36),
(4,1),(4,7),(4,8),(4,9),(4,10),(4,11),(4,12),(4,13),(4,14),(4,22),(4,24),(4,25),(4,32),(4,34),(4,35),(4,36);

-- 总仓库库存(供货给各门店)
INSERT INTO `stock` (`drug_id`,`store_id`,`batch_no`,`quantity`,`warning_quantity`,`production_date`,`expiry_date`,`update_time`) VALUES
(1,4,'B20240101',600,100,'2024-01-10','2027-01-09',NOW()),
(2,4,'B20240201',420,100,'2024-02-10','2026-02-09',NOW()),
(3,4,'B20240301',380,100,'2024-03-10','2026-03-09',NOW()),
(4,4,'B20240302',300,80,'2024-03-15','2026-03-14',NOW()),
(5,4,'B20240102',800,150,'2024-01-20','2027-01-19',NOW()),
(6,4,'B20240103',450,100,'2024-01-25','2027-01-24',NOW()),
(7,4,'B20240401',260,80,'2024-04-01','2026-03-31',NOW()),
(8,4,'B20240402',240,80,'2024-04-05','2026-04-04',NOW()),
(9,4,'B20240501',1200,200,'2024-05-01','2026-04-30',NOW()),
(10,4,'B20240502',500,100,'2024-05-10','2026-05-09',NOW()),
(11,4,'B20240601',360,80,'2024-06-01','2026-05-31',NOW()),
(12,4,'B20240602',700,150,'2024-06-10','2027-06-09',NOW());

-- =============================================================
-- 示例账号汇总
-- -------------------------------------------------------------
-- admin     / admin123   超级管理员(全部门店)
-- manager   / 123456     店长(人民路总店)
-- staff     / 123456     店员(人民路总店)
-- warehouse / 123456     仓管员(总仓库)
-- =============================================================
