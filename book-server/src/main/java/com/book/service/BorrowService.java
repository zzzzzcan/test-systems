package com.book.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.book.bean.Borrow;

import java.util.List;

public interface BorrowService extends IService<Borrow> {
    boolean borrowBook(Integer userId, Integer bookId);
    boolean returnBook(Integer borrowId);
    List<Borrow> getUserBorrows(Integer userId);
    IPage<Borrow> getBorrowPage(Page<Borrow> page, Integer status);
    IPage<Borrow> getOverdueBooks(Page<Borrow> page);
    long countOverdue();
    IPage<Borrow> getUserBorrowPage(Page<Borrow> page, Integer userId);
    
    List<Borrow> getRecentBorrows(int limit);
}