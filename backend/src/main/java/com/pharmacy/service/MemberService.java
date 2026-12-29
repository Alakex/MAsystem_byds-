package com.pharmacy.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.Member;

public interface MemberService extends IService<Member> {

    IPage<Member> pageQuery(long page, long size, String kw);

    boolean addMember(Member member);
}
