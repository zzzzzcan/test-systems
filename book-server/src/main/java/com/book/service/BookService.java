package com.book.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.book.bean.Book;

import java.util.List;

public interface BookService extends IService<Book> {
    IPage<Book> search(Page<Book> page, String bookName, String author, Integer categoryId);
    boolean updateStock(Integer bookId, Integer delta);
    
    List<Book> getHotBooks(int limit);
}