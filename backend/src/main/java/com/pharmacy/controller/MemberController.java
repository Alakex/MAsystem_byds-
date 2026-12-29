package com.pharmacy.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pharmacy.common.PageResult;
import com.pharmacy.common.Result;
import com.pharmacy.entity.Member;
import com.pharmacy.entity.MemberPointsLog;
import com.pharmacy.service.MemberPointsLogService;
import com.pharmacy.service.MemberService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 会员管理
 */
@RestController
@RequestMapping("/member")
public class MemberController {

    @Resource
    private MemberService memberService;
    @Resource
    private MemberPointsLogService pointsLogService;

    @GetMapping("/page")
    public Result<PageResult<Member>> page(@RequestParam(defaultValue = "1") long page,
                                           @RequestParam(defaultValue = "10") long size,
                                           @RequestParam(required = false) String kw) {
        return Result.ok(PageResult.of(memberService.pageQuery(page, size, kw)));
    }

    @GetMapping("/list")
    public Result<List<Member>> list() {
        return Result.ok(memberService.list(new LambdaQueryWrapper<Member>()
                .eq(Member::getStatus, 1).orderByDesc(Member::getId)));
    }

    @GetMapping("/{id}")
    public Result<Member> getById(@PathVariable Long id) {
        return Result.ok(memberService.getById(id));
    }

    @PostMapping
    public Result<?> add(@RequestBody Member member) {
        memberService.addMember(member);
        return Result.ok();
    }

    @PutMapping
    public Result<?> update(@RequestBody Member member) {
        memberService.updateById(member);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        memberService.removeById(id);
        return Result.ok();
    }

    @GetMapping("/pointsLog/{memberId}")
    public Result<List<MemberPointsLog>> pointsLog(@PathVariable Long memberId) {
        return Result.ok(pointsLogService.list(new LambdaQueryWrapper<MemberPointsLog>()
                .eq(MemberPointsLog::getMemberId, memberId)
                .orderByDesc(MemberPointsLog::getId)));
    }
}
