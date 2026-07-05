package com.book.common;

import java.util.List;

public class PageVO<T> {
    private List<T> list;
    private Long total;

    public PageVO() {}

    public PageVO(List<T> list, Long total) {
        this.list = list;
        this.total = total;
    }

    public List<T> getList() {
        return list;
    }

    public void setList(List<T> list) {
        this.list = list;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }
}