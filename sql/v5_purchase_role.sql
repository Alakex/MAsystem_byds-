-- =============================================================
-- v5 调整: 采购权限归属仓管员, 管理员审批, 店长只接收配送
-- 可重复执行
-- =============================================================

-- 1. 店长不再拥有采购相关菜单: 供应商(10) / 采购管理(13) / 入库记录(14) / 采购计划(22)
DELETE FROM `sys_role_menu` WHERE `role_id` = 2 AND `menu_id` IN (10, 13, 14, 22);

-- 2. 仓管员增加: 药品分类(8) / 供应商(10)
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`)
SELECT 4, 8 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_role_menu` WHERE `role_id` = 4 AND `menu_id` = 8);
INSERT INTO `sys_role_menu` (`role_id`,`menu_id`)
SELECT 4, 10 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `sys_role_menu` WHERE `role_id` = 4 AND `menu_id` = 10);

-- 3. 校验
SELECT r.role_key, COUNT(rm.menu_id) AS menu_count
FROM `sys_role` r LEFT JOIN `sys_role_menu` rm ON rm.role_id = r.id
GROUP BY r.id, r.role_key ORDER BY r.id;

SELECT menu_id FROM `sys_role_menu` WHERE `role_id` = 2 AND `menu_id` IN (10, 13, 14, 22);
