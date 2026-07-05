package com.book.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.bean.User;
import com.book.common.Result;
import com.book.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        
        User user = userService.login(username, password);
        if (user != null) {
            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("createDate", user.getCreateDate());
            return Result.success(data);
        }
        return Result.error("用户名或密码错误");
    }

    @PostMapping("/register")
    public Result register(@RequestBody User s) {
        String name = s.getUsername();
        User u = userService.getOne(new QueryWrapper<User>().eq("username", name));
        if (u != null) {
            return Result.error("用户名已存在!");
        }
        String phone = s.getPhone();
        User u1 = userService.getOne(new QueryWrapper<User>().eq("phone", phone));
        if (u1 != null) {
            return Result.error("手机号已存在!");
        }
        // 添加用户信息
        userService.save(s);
        return Result.success();
    }

    @GetMapping("/page")
    public Result getPage(@RequestParam(defaultValue = "1") Integer pageNum, 
                          @RequestParam(defaultValue = "10") Integer pageSize,
                          @RequestParam(required = false) String username,
                          @RequestParam(required = false) Integer status) {
        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            wrapper.like("username", username);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_date");
        return Result.success(userService.page(page, wrapper));
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        return Result.success(userService.getById(id));
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Integer id, @RequestBody User user) {
        user.setId(id);
        if (userService.updateById(user)) {
            return Result.success();
        }
        return Result.error("更新失败");
    }

    @PostMapping
    public Result save(@RequestBody User user) {
        String name = user.getUsername();
        User u = userService.getOne(new QueryWrapper<User>().eq("username", name));
        if (u != null) {
            return Result.error("用户名已存在!");
        }
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            String phone = user.getPhone();
            User u1 = userService.getOne(new QueryWrapper<User>().eq("phone", phone));
            if (u1 != null) {
                return Result.error("手机号已存在!");
            }
        }
        user.setCreateDate(new Date());
        userService.save(user);
        return Result.success();
    }

    @PutMapping("/resetPassword/{id}")
    public Result resetPassword(@PathVariable Integer id) {
        User user = userService.getById(id);
        if (user != null) {
            user.setPassword("123456");
            userService.updateById(user);
            return Result.success();
        }
        return Result.error("重置失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        if (userService.removeById(id)) {
            return Result.success();
        }
        return Result.error("删除失败");
    }
}