package com.pharmacy.controller;

import com.pharmacy.common.Result;
import com.pharmacy.common.annotation.RequireRole;
import com.pharmacy.service.BackupService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据备份与恢复(仅管理员)
 */
@RestController
@RequestMapping("/backup")
@RequireRole("admin")
public class BackupController {

    @Resource
    private BackupService backupService;

    @GetMapping("/export")
    public Result<String> export() {
        return Result.ok("导出成功", backupService.exportData());
    }

    @PostMapping("/import")
    public Result<?> importData(@RequestBody String json) {
        backupService.importData(json);
        return Result.ok("数据恢复成功", null);
    }
}
