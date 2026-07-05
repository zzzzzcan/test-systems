package com.book.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.book.bean.Notice;

import java.util.List;

public interface NoticeService extends IService<Notice> {
    IPage<Notice> search(Page<Notice> page, String keyword);
    
    List<Notice> listRecent();
}
