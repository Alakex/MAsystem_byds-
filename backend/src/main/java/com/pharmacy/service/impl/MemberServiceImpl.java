package com.pharmacy.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.Member;
import com.pharmacy.mapper.MemberMapper;
import com.pharmacy.service.MemberService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    @Override
    public IPage<Member> pageQuery(long page, long size, String kw) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(kw)) {
            wrapper.and(w -> w.like(Member::getName, kw)
                    .or().like(Member::getPhone, kw)
                    .or().like(Member::getMemberNo, kw));
        }
        wrapper.orderByDesc(Member::getId);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public boolean addMember(Member member) {
        member.setMemberNo("M" + RandomUtil.randomNumbers(6));
        member.setPoints(0);
        member.setTotalConsumption(BigDecimal.ZERO);
        member.setLevel("普通会员");
        if (member.getStatus() == null) {
            member.setStatus(1);
        }
        return save(member);
    }
}
