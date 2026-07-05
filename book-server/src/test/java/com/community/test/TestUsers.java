package com.community.test;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.book.App;
import com.book.bean.User;
import com.book.mapper.UserMapper;

import java.util.List;

/**
 * 测试类 单元测试
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = {App.class})
public class TestUsers {

    //要测试的服务类
    @Autowired
    UserMapper userMapper;

    /**
     * 01-查询所有的数据
     */
    @Test
    public void testQuery(){
        List<User> usersList = userMapper.selectList(null);
        for (User users : usersList) {
            System.out.println(users);
        }
    }
}
