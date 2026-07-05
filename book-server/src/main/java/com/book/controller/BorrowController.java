package com.book.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.bean.Borrow;
import com.book.common.Result;
import com.book.service.BorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/borrow")
public class BorrowController {
    @Autowired
    private BorrowService borrowService;
    @GetMapping("/page")
    public Result getPage(@RequestParam(defaultValue = "1") Integer pageNum, 
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) Integer status) {
        Page<Borrow> page = new Page<>(pageNum, pageSize);
        return Result.success(borrowService.getBorrowPage(page, status));
    }
    @PostMapping
    public Result borrowBook(@RequestBody Map<String, Integer> params) {
        Integer userId = params.get("userId");
        Integer bookId = params.get("bookId");
        
        if (borrowService.borrowBook(userId, bookId)) {
            return Result.success();
        }
        return Result.error("借阅失败，库存不足");
    }
    @PutMapping("/return/{id}")
    public Result returnBook(@PathVariable Integer id) {
        if (borrowService.returnBook(id)) {
            return Result.success();
        }
        return Result.error("归还失败");
    }

    @GetMapping("/user/{userId}")
    public Result getUserBorrows(@PathVariable Integer userId) {
        return Result.success(borrowService.getUserBorrows(userId));
    }

    @GetMapping("/my")
    public Result getMyBorrows(@RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize,
                               @RequestParam Integer userId) {
        Page<Borrow> page = new Page<>(pageNum, pageSize);
        return Result.success(borrowService.getUserBorrowPage(page, userId));
    }

    @GetMapping("/overdue/page")
    public Result getOverdueBooks(@RequestParam(defaultValue = "1") Integer pageNum, 
                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Borrow> page = new Page<>(pageNum, pageSize);
        return Result.success(borrowService.getOverdueBooks(page));
    }

    @GetMapping("/overdue/count")
    public Result countOverdue() {
        Map<String, Long> result = new HashMap<>();
        result.put("count", borrowService.countOverdue());
        return Result.success(result);
    }

    @GetMapping("/recent")
    public Result getRecentBorrows(@RequestParam(defaultValue = "5") int limit) {
        return Result.success(borrowService.getRecentBorrows(limit));
    }
}
