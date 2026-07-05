package com.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.bean.Book;
import com.book.bean.Category;
import com.book.mapper.BookMapper;
import com.book.service.BookService;
import com.book.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    @Autowired
    private CategoryService categoryService;

    @Override
    public IPage<Book> search(Page<Book> page, String bookName, String author, Integer categoryId) {
        try {
            QueryWrapper<Book> wrapper = new QueryWrapper<>();
            // 只在参数有效时添加条件
            if (bookName != null && !bookName.trim().isEmpty()) {
                wrapper.like("book_name", bookName.trim());
            }
            if (author != null && !author.trim().isEmpty()) {
                wrapper.like("author", author.trim());
            }
            // 确保categoryId大于0才添加条件，避免传入0或负数
            if (categoryId != null && categoryId > 0) {
                wrapper.eq("category_id", categoryId);
            }
            // 使用baseMapper.selectPage确保分页正确执行
            IPage<Book> bookPage = baseMapper.selectPage(page, wrapper);
            
            // 填充分类名称
            if (bookPage != null && bookPage.getRecords() != null) {
                fillCategoryNames(bookPage.getRecords());
            }
            
            return bookPage;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    private void fillCategoryNames(List<Book> books) {
        for (Book book : books) {
            if (book.getCategoryId() != null) {
                Category category = categoryService.getById(book.getCategoryId());
                if (category != null) {
                    book.setCategoryName(category.getCategoryName());
                }
            }
        }
    }

    @Override
    @Transactional
    public boolean updateStock(Integer bookId, Integer delta) {
        Book book = super.getById(bookId);
        if (book == null) {
            return false;
        }
        int newStock = book.getStock() + delta;
        if (newStock < 0) {
            return false;
        }
        book.setStock(newStock);
        return updateById(book);
    }

    @Override
    public List<Book> getHotBooks(int limit) {
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("stock");
        wrapper.last("LIMIT " + limit);
        List<Book> books = list(wrapper);
        fillCategoryNames(books);
        return books;
    }
}