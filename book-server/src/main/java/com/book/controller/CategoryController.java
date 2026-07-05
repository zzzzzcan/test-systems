package com.book.controller;

import com.book.bean.Category;
import com.book.common.Result;
import com.book.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result listAll() {
        return Result.success(categoryService.listAll());
    }

    @GetMapping("/list")
    public Result list() {
        return Result.success(categoryService.listAll());
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(categoryService.getById(id));
    }

    @PostMapping
    public Result add(@RequestBody Category category) {
        if (categoryService.save(category)) {
            return Result.success();
        }
        return Result.error("添加失败");
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Integer id, @RequestBody Category category) {
        category.setId(id);
        if (categoryService.updateById(category)) {
            return Result.success();
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        if (categoryService.removeById(id)) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}