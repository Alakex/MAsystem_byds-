package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.MemberHealth;

import java.util.List;

public interface MemberHealthService extends IService<MemberHealth> {

    List<MemberHealth> listByMember(Long memberId);
}
