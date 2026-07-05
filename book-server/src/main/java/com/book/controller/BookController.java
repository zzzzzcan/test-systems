package com.book.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.bean.Book;
import com.book.bean.Category;
import com.book.common.Result;
import com.book.service.BookService;
import com.book.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.bean.Borrow;
import com.book.service.BorrowService;
import com.book.service.NoticeService;
import com.book.service.UserService;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/page")
    public Result getPage(@RequestParam(defaultValue = "1") Integer pageNum, 
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String bookName,
                          @RequestParam(required = false) String author,
                          @RequestParam(required = false) Integer categoryId) {
        Page<Book> page = new Page<>(pageNum, pageSize);
        return Result.success(bookService.search(page, bookName, author, categoryId));
    }

    // 测试接口：获取所有图书（非分页）
    @GetMapping("/list")
    public Result list() {
        List<Book> books = bookService.list();
        // 填充分类名称
        for (Book book : books) {
            if (book.getCategoryId() != null) {
                Category category = categoryService.getById(book.getCategoryId());
                if (category != null) {
                    book.setCategoryName(category.getCategoryName());
                }
            }
        }
        return Result.success(books);
    }


    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Book book = bookService.getById(id);
        if (book != null && book.getCategoryId() != null) {
            Category category = categoryService.getById(book.getCategoryId());
            if (category != null) {
                book.setCategoryName(category.getCategoryName());
            }
        }
        return Result.success(book);
    }

    @PostMapping
    public Result add(@RequestBody Book book) {
        if (bookService.save(book)) {
            return Result.success();
        }
        return Result.error("添加失败");
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Integer id, @RequestBody Book book) {
        book.setId(id);
        if (bookService.updateById(book)) {
            return Result.success();
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        if (bookService.removeById(id)) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    @PutMapping("/{id}/stock")
    public Result updateStock(@PathVariable Integer id, @RequestParam Integer delta) {
        if (bookService.updateStock(id, delta)) {
            return Result.success();
        }
        return Result.error("库存更新失败");
    }

    @GetMapping("/stats")
    public Result stats() {
        // 1.图书总数
        int bookCount = bookService.count();
        // 2.读者总数
        int userCount = userService.count();
        // 3.借阅中（未归还记录）
        LambdaQueryWrapper<Borrow> borrowWrapper = new LambdaQueryWrapper<>();
        borrowWrapper.isNull(Borrow::getReturnTime);
        int borrowCount = borrowService.count(borrowWrapper);
        // 4.公告总数
        int noticeCount = noticeService.count();

        // 封装数字数组，匹配你的Result格式
        List<Integer> data = Arrays.asList(bookCount, userCount, borrowCount, noticeCount);
        return Result.success(data);
    }

    @GetMapping("/hot")
    public Result getHotBooks(@RequestParam(defaultValue = "6") int limit) {
        List<Book> books = bookService.getHotBooks(limit);
        
        // 转换为前端期望的格式
        List<Map<String, Object>> result = books.stream().map(book -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", book.getId());
            map.put("coverImage", book.getCover() != null ? book.getCover() : "");
            map.put("title", book.getBookName());
            map.put("author", book.getAuthor());
            map.put("description", book.getDesc() != null ? book.getDesc() : "暂无描述");
            return map;
        }).collect(Collectors.toList());
        
        return Result.success(result);
    }
}
