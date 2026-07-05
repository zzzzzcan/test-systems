package com.book.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.book.bean.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {
    List<Category> listAll();
}