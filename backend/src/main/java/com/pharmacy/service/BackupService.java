package com.pharmacy.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据备份与恢复(基于 JSON 全表导出/导入)
 */
@Service
public class BackupService {

    private static final String[] TABLES = {
            "sys_user", "sys_role", "sys_menu", "sys_role_menu", "sys_store",
            "drug_category", "supplier", "drug", "stock", "stock_in",
            "purchase_order", "purchase_order_item", "sale_order", "sale_order_item",
            "member", "member_points_log",
            "sys_config", "sys_oper_log", "purchase_plan", "purchase_plan_item",
            "stock_out", "delivery_order", "payment_record", "member_activity"
    };

    @Resource
    private JdbcTemplate jdbcTemplate;

    public String exportData() {
        Map<String, Object> data = new LinkedHashMap<>();
        for (String t : TABLES) {
            try {
                data.put(t, jdbcTemplate.queryForList("SELECT * FROM " + t));
            } catch (Exception e) {
                data.put(t, Collections.emptyList());
            }
        }
        data.put("_exportTime", DateUtil.now());
        return JSONUtil.toJsonStr(data);
    }

    @Transactional(rollbackFor = Exception.class)
    public void importData(String json) {
        JSONObject obj = JSONUtil.parseObj(json);
        for (String t : TABLES) {
            if (!obj.containsKey(t)) {
                continue;
            }
            JSONArray rows = obj.getJSONArray(t);
            if (rows == null) {
                continue;
            }
            jdbcTemplate.update("DELETE FROM " + t);
            for (int i = 0; i < rows.size(); i++) {
                JSONObject row = rows.getJSONObject(i);
                if (row == null || row.isEmpty()) {
                    continue;
                }
                List<String> keys = new ArrayList<>(row.keySet());
                String[] marks = new String[keys.size()];
                Arrays.fill(marks, "?");
                Object[] vals = new Object[keys.size()];
                for (int k = 0; k < keys.size(); k++) {
                    vals[k] = row.get(keys.get(k));
                }
                jdbcTemplate.update("INSERT INTO " + t + " (" + String.join(",", keys) + ") VALUES (" + String.join(",", marks) + ")", vals);
            }
        }
    }
}
