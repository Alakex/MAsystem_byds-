package com.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pharmacy.entity.DrugCategory;

import java.util.List;

public interface DrugCategoryService extends IService<DrugCategory> {

    List<DrugCategory> listTree();
}
