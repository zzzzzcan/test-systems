package com.book.common;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.HashMap;
import java.util.Map;

public class PageUtil {

    public static <T> Map<String, Object> toMap(IPage<T> page) {
        Map<String, Object> result = new HashMap<>();
        result.put("list", page.getRecords());
        result.put("total", page.getTotal());
        result.put("pageNum", page.getCurrent());
        result.put("pageSize", page.getSize());
        result.put("pages", page.getPages());
        return result;
    }

    public static <T> PageVO<T> toVO(IPage<T> page) {
        return new PageVO<>(page.getRecords(), page.getTotal());
    }
}