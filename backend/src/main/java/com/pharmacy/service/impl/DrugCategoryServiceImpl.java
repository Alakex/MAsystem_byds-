package com.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pharmacy.entity.DrugCategory;
import com.pharmacy.mapper.DrugCategoryMapper;
import com.pharmacy.service.DrugCategoryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DrugCategoryServiceImpl extends ServiceImpl<DrugCategoryMapper, DrugCategory> implements DrugCategoryService {

    @Override
    public List<DrugCategory> listTree() {
        List<DrugCategory> all = list(new LambdaQueryWrapper<DrugCategory>().orderByAsc(DrugCategory::getSort));
        Map<Long, List<DrugCategory>> childrenMap = all.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));
        for (DrugCategory c : all) {
            c.setChildren(childrenMap.get(c.getId()));
        }
        return all.stream()
                .filter(c -> c.getParentId() == null || c.getParentId() == 0L)
                .collect(Collectors.toList());
    }
}
