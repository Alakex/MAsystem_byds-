-- ============================================================
-- 连锁药店运营管理系统 —— 首页演示数据(可选)
-- ============================================================
-- 用途：为首页看板/工作台生成"最近 14 天"的销售流水，
--       让管理员、店长、店员三种角色的首页都有真实可见的图表与数字。
-- 说明：脚本可重复执行，每次执行都会先删除上一次生成的演示订单
--       （订单号以 DM 开头），不会影响你手工录入的真实单据。
-- 执行：mysql -uroot -p pharmacy_db < demo_sales.sql
-- ============================================================
USE pharmacy_db;
SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1. 补两个门店的收银员账号(演示用，密码都是 123456)
-- ------------------------------------------------------------
INSERT INTO sys_user (username, password, real_name, phone, role_id, store_id, status, create_time, update_time, deleted)
SELECT 'cashier2', 'e10adc3949ba59abbe56e057f20f883e', '李娜', '13800000004', 3, 2, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'cashier2');

INSERT INTO sys_user (username, password, real_name, phone, role_id, store_id, status, create_time, update_time, deleted)
SELECT 'cashier3', 'e10adc3949ba59abbe56e057f20f883e', '王强', '13800000005', 3, 3, 1, NOW(), NOW(), 0
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username = 'cashier3');

-- ------------------------------------------------------------
-- 2. 清掉上一次生成的演示订单
-- ------------------------------------------------------------
DELETE FROM sale_order_item WHERE order_id IN (SELECT id FROM sale_order WHERE order_no LIKE 'DM%');
DELETE FROM sale_order WHERE order_no LIKE 'DM%';

-- ------------------------------------------------------------
-- 3. 生成最近 14 天的销售单
--    每天 3 家门店各 1~3 单，门店 1 今天多 1 单
--    单据时间落在 08:00-19:00 之间
-- ------------------------------------------------------------
DROP PROCEDURE IF EXISTS gen_demo_sales;
DELIMITER $$
CREATE PROCEDURE gen_demo_sales()
BEGIN
    DECLARE d INT DEFAULT 0;      -- 第几天前
    DECLARE st INT DEFAULT 1;     -- 门店
    DECLARE k INT DEFAULT 1;      -- 当天第几单
    DECLARE n INT DEFAULT 1;      -- 当天单量
    DECLARE oid BIGINT DEFAULT 0;
    DECLARE op BIGINT DEFAULT NULL;
    DECLARE dt DATETIME;

    WHILE d < 14 DO
        SET dt = DATE_SUB(CURDATE(), INTERVAL d DAY);
        SET st = 1;
        WHILE st <= 3 DO
            SET n = 1 + FLOOR(RAND() * 3);
            IF d = 0 AND st = 1 THEN
                SET n = n + 1;
            END IF;
            SET k = 1;
            WHILE k <= n DO
                IF st = 1 THEN
                    SET op = IF(k % 2 = 0, 2, 3);
                ELSEIF st = 2 THEN
                    SET op = (SELECT id FROM sys_user WHERE username = 'cashier2');
                ELSE
                    SET op = (SELECT id FROM sys_user WHERE username = 'cashier3');
                END IF;

                INSERT INTO sale_order
                    (order_no, store_id, member_id, total_amount, discount_amount, pay_amount, payment_method, operator_id, create_time)
                VALUES
                    (CONCAT('DM', DATE_FORMAT(dt, '%Y%m%d'), st, LPAD(k, 2, '0')), st, NULL, 0, 0, 0,
                     ELT(1 + FLOOR(RAND() * 3), '现金', '微信', '支付宝'), op,
                     TIMESTAMP(dt, SEC_TO_TIME(8 * 3600 + FLOOR(RAND() * 11) * 3600 + FLOOR(RAND() * 60) * 60)));
                SET oid = LAST_INSERT_ID();

                INSERT INTO sale_order_item (order_id, drug_id, quantity, sale_price, amount)
                SELECT oid, t.drug_id, t.qty, dd.sale_price, ROUND(dd.sale_price * t.qty, 2)
                FROM (SELECT s.drug_id, 1 + FLOOR(RAND() * 3) AS qty
                      FROM stock s
                      WHERE s.store_id = st AND s.quantity > 0
                      GROUP BY s.drug_id
                      ORDER BY RAND()
                      LIMIT 3) t
                JOIN drug dd ON dd.id = t.drug_id;

                UPDATE sale_order o
                SET o.total_amount = IFNULL((SELECT SUM(amount) FROM sale_order_item WHERE order_id = o.id), 0)
                WHERE o.id = oid;

                UPDATE sale_order o
                SET o.pay_amount = o.total_amount - o.discount_amount
                WHERE o.id = oid;

                SET k = k + 1;
            END WHILE;
            SET st = st + 1;
        END WHILE;
        SET d = d + 1;
    END WHILE;
END$$
DELIMITER ;

CALL gen_demo_sales();
DROP PROCEDURE gen_demo_sales;

-- ------------------------------------------------------------
-- 4. 结果核对
-- ------------------------------------------------------------
SELECT COUNT(*)                                                   AS 演示订单数,
       IFNULL(SUM(pay_amount), 0)                                 AS 演示总金额,
       IFNULL(SUM(CASE WHEN DATE(create_time) = CURDATE()
                       THEN pay_amount ELSE 0 END), 0)            AS 今日金额
FROM sale_order
WHERE order_no LIKE 'DM%';
