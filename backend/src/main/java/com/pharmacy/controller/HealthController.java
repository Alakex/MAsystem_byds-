package com.pharmacy.controller;

import com.pharmacy.common.Result;
import com.pharmacy.entity.MemberHealth;
import com.pharmacy.service.MemberHealthService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 会员健康档案
 */
@RestController
@RequestMapping("/health")
public class HealthController {

    @Resource
    private MemberHealthService memberHealthService;

    @GetMapping("/{memberId}")
    public Result<List<MemberHealth>> list(@PathVariable Long memberId) {
        return Result.ok(memberHealthService.listByMember(memberId));
    }

    @PostMapping
    public Result<?> add(@RequestBody MemberHealth health) {
        health.setId(null);
        memberHealthService.save(health);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody MemberHealth health) {
        memberHealthService.updateById(health);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        memberHealthService.removeById(id);
        return Result.ok();
    }
}
