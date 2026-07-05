package com.book.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("borrow")
public class Borrow {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("user_id")
    private Integer userId;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String phone;

    @TableField("book_id")
    private Integer bookId;

    @TableField(exist = false)
    private String bookName;

    @TableField("borrow_time")
    private Date borrowTime;

    @TableField("expire_time")
    private Date expireTime;

    @TableField("return_time")
    private Date returnTime;

    @TableField("status")
    private Integer status;
}