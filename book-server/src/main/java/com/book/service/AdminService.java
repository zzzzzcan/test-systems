package com.book.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.book.bean.Admin;

public interface AdminService extends IService<Admin> {
    Admin login(String username, String password);
}