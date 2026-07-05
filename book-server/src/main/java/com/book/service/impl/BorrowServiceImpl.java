package com.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.bean.Book;
import com.book.bean.Borrow;
import com.book.bean.User;
import com.book.mapper.BorrowMapper;
import com.book.service.BookService;
import com.book.service.BorrowService;
import com.book.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class BorrowServiceImpl extends ServiceImpl<BorrowMapper, Borrow> implements BorrowService {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @Override
    @Transactional
    public boolean borrowBook(Integer userId, Integer bookId) {
        Book book = bookService.getById(bookId);
        if (book == null || book.getStock() <= 0) {
            return false;
        }

        bookService.updateStock(bookId, -1);

        Borrow borrow = new Borrow();
        borrow.setUserId(userId);
        borrow.setBookId(bookId);
        borrow.setBorrowTime(new Date());
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 30);
        borrow.setExpireTime(calendar.getTime());
        borrow.setStatus(1);

        return save(borrow);
    }

    @Override
    @Transactional
    public boolean returnBook(Integer borrowId) {
        Borrow borrow = getById(borrowId);
        if (borrow == null || borrow.getStatus() != 1) {
            return false;
        }

        borrow.setReturnTime(new Date());
        borrow.setStatus(2);
        updateById(borrow);

        bookService.updateStock(borrow.getBookId(), 1);

        return true;
    }

    @Override
    public List<Borrow> getUserBorrows(Integer userId) {
        QueryWrapper<Borrow> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("borrow_time");
        List<Borrow> borrows = list(wrapper);
        fillBorrowDetails(borrows);
        return borrows;
    }

    @Override
    public IPage<Borrow> getBorrowPage(Page<Borrow> page, Integer status) {
        QueryWrapper<Borrow> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("borrow_time");
        IPage<Borrow> borrowPage = page(page, wrapper);
        fillBorrowDetails(borrowPage.getRecords());
        return borrowPage;
    }

    @Override
    public IPage<Borrow> getOverdueBooks(Page<Borrow> page) {
        QueryWrapper<Borrow> wrapper = new QueryWrapper<>();
        wrapper.lt("expire_time", new Date());
        wrapper.ne("status", 2);
        IPage<Borrow> borrowPage = page(page, wrapper);
        fillBorrowDetails(borrowPage.getRecords());
        return borrowPage;
    }

    @Override
    public long countOverdue() {
        QueryWrapper<Borrow> wrapper = new QueryWrapper<>();
        wrapper.lt("expire_time", new Date());
        wrapper.ne("status", 2);
        return count(wrapper);
    }

    @Override
    public IPage<Borrow> getUserBorrowPage(Page<Borrow> page, Integer userId) {
        QueryWrapper<Borrow> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("borrow_time");
        IPage<Borrow> borrowPage = page(page, wrapper);
        fillBorrowDetails(borrowPage.getRecords());
        return borrowPage;
    }

    @Override
    public List<Borrow> getRecentBorrows(int limit) {
        QueryWrapper<Borrow> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("borrow_time");
        wrapper.last("LIMIT " + limit);
        List<Borrow> borrows = list(wrapper);
        fillBorrowDetails(borrows);
        return borrows;
    }

    private void fillBorrowDetails(List<Borrow> borrows) {
        for (Borrow borrow : borrows) {
            if (borrow.getUserId() != null) {
                User user = userService.getById(borrow.getUserId());
                if (user != null) {
                    borrow.setUserName(user.getUsername());
                    borrow.setPhone(user.getPhone());
                }
            }
            if (borrow.getBookId() != null) {
                Book book = bookService.getById(borrow.getBookId());
                if (book != null) {
                    borrow.setBookName(book.getBookName());
                }
            }
        }
    }
}