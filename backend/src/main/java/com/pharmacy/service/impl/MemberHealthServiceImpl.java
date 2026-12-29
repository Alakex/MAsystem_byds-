package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.Member;
import com.pharmacy.entity.MemberHealth;
import com.pharmacy.mapper.MemberHealthMapper;
import com.pharmacy.service.MemberHealthService;
import com.pharmacy.service.MemberService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberHealthServiceImpl extends ServiceImpl<MemberHealthMapper, MemberHealth> implements MemberHealthService {

    @Resource
    private MemberService memberService;

    @Override
    public List<MemberHealth> listByMember(Long memberId) {
        List<MemberHealth> list = list(new LambdaQueryWrapper<MemberHealth>()
                .eq(MemberHealth::getMemberId, memberId)
                .orderByDesc(MemberHealth::getRecordDate)
                .orderByDesc(MemberHealth::getId));
        Member member = memberService.getById(memberId);
        for (MemberHealth h : list) {
            if (member != null) {
                h.setMemberName(member.getName());
                h.setMemberNo(member.getMemberNo());
            }
        }
        return list;
    }
}
