package com.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.bean.Notice;
import com.book.mapper.NoticeMapper;
import com.book.service.NoticeService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    public IPage<Notice> search(Page<Notice> page, String keyword) {
        QueryWrapper<Notice> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like("title", keyword);
        }
        wrapper.orderByDesc("create_time");
        return page(page, wrapper);
    }

    @Override
    public boolean save(Notice notice) {
        notice.setCreateTime(new Date());
        notice.setUpdateTime(new Date());
        return super.save(notice);
    }

    @Override
    public boolean updateById(Notice notice) {
        notice.setUpdateTime(new Date());
        return super.updateById(notice);
    }

    @Override
    public List<Notice> listRecent() {
        QueryWrapper<Notice> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("create_time");
        wrapper.last("LIMIT 5");
        return list(wrapper);
    }
}
