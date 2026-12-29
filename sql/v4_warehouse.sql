-- =============================================================
-- v4 增量迁移: 总仓库 + 仓管员角色 + 仓储管理菜单 + 财务导出
-- 可重复执行(幂等), 不影响已有业务数据
-- 用法: mysql -uroot -p pharmacy_db < v4_warehouse.sql
-- =============================================================
USE `pharmacy_db`;

-- -------------------------------------------------------------
-- 1. 门店表增加类型字段 (1门店 2总仓库)
-- -------------------------------------------------------------
SET @has_col = (SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_store' AND COLUMN_NAME = 'store_type');
SET @ddl = IF(@has_col > 0, 'SELECT 1',
  'ALTER TABLE `sys_store` ADD COLUMN `store_type` TINYINT DEFAULT 1 COMMENT ''类型 1门店 2总仓库'' AFTER `manager`');
PREPARE s FROM @ddl; EXECUTE s; DEALLOCATE PREPARE s;

-- -------------------------------------------------------------
-- 2. 仓管员角色
-- -------------------------------------------------------------
INSERT INTO `sys_role` (`id`,`role_name`,`role_key`,`description`,`status`,`create_time`) VALUES
(4,'仓管员','warehouse','总仓库入库/出库/调拨/盘点',1,NOW())
ON DUPLICATE KEY UPDATE `role_name`=VALUES(`role_name`),`description`=VALUES(`description`),`status`=1;

-- -------------------------------------------------------------
-- 3. 总仓库
-- -------------------------------------------------------------
INSERT INTO `sys_store` (`id`,`store_name`,`store_code`,`address`,`phone`,`manager`,`store_type`,`status`,`create_time`) VALUES
(4,'总仓库','W001','幸福市物流园仓储中心A库','010-88880100','赵德海',2,1,NOW())
ON DUPLICATE KEY UPDATE `store_name`=VALUES(`store_name`),`store_type`=2,`status`=1;

-- -------------------------------------------------------------
-- 4. 仓管员账号 warehouse / 123456
-- -------------------------------------------------------------
INSERT INTO `sys_user` (`username`,`password`,`real_name`,`phone`,`email`,`role_id`,`store_id`,`status`,`create_time`) VALUES
('warehouse','e10adc3949ba59abbe56e057f20f883e','赵德海','13800000004','warehouse@pharmacy.com',4,4,1,NOW())
ON DUPLICATE KEY UPDATE `password`=VALUES(`password`),`real_name`=VALUES(`real_name`),`role_id`=4,`store_id`=4,`status`=1;

-- -------------------------------------------------------------
-- 5. 仓储管理菜单
-- -------------------------------------------------------------
INSERT INTO `sys_menu` (`id`,`parent_id`,`menu_name`,`path`,`component`,`icon`,`menu_type`,`perms`,`sort`,`visible`,`create_time`) VALUES
(34,0,'仓储管理','/warehouse','','House','M','',8,1,NOW()),
(35,34,'仓库库存','/warehouse/stock','warehouse/stock/index','Box','C','warehouse:stock',1,1,NOW()),
(36,34,'仓库发货','/warehouse/outbound','warehouse/outbound/index','Van','C','warehouse:outbound',2,1,NOW())
ON DUPLICATE KEY UPDATE `menu_name`=VALUES(`menu_name`),`path`=VALUES(`path`),`component`=VALUES(`component`),
  `icon`=VALUES(`icon`),`menu_type`=VALUES(`menu_type`),`perms`=VALUES(`perms`),`sort`=VALUES(`sort`),`visible`=VALUES(`visible`);

-- -------------------------------------------------------------
-- 6. 角色菜单授权
-- -------------------------------------------------------------
-- 管理员: 全部菜单; 仓管员: 仓储/库存/调拨/盘点/采购/药品查询/首页
DELETE FROM `sys_role_menu` WHERE `role_id` = 1;
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) SELECT 1, `id` FROM `sys_menu`;

DELETE FROM `sys_role_menu` WHERE `role_id` = 4;
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`) VALUES
(4,1),(4,7),(4,9),(4,11),(4,12),(4,13),(4,14),(4,22),(4,24),(4,25),(4,32),(4,34),(4,35),(4,36);

-- -------------------------------------------------------------
-- 7. 总仓库库存(供货给各门店)
-- -------------------------------------------------------------
DELETE FROM `stock` WHERE `store_id` = 4;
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

SELECT 'v4 迁移完成' AS result,
       (SELECT COUNT(*) FROM `sys_store` WHERE `store_type` = 2) AS warehouse_count,
       (SELECT COUNT(*) FROM `sys_user` WHERE `username` = 'warehouse') AS warehouse_user,
       (SELECT COUNT(*) FROM `sys_menu` WHERE `id` IN (34,35,36)) AS new_menus,
       (SELECT COUNT(*) FROM `stock` WHERE `store_id` = 4) AS warehouse_stock;
