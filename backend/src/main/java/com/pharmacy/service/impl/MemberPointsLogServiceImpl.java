package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.MemberPointsLog;
import com.pharmacy.mapper.MemberPointsLogMapper;
import com.pharmacy.service.MemberPointsLogService;
import org.springframework.stereotype.Service;

@Service
public class MemberPointsLogServiceImpl extends ServiceImpl<MemberPointsLogMapper, MemberPointsLog> implements MemberPointsLogService {
}
