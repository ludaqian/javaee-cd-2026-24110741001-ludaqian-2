package com.lab.scenic.dto;

import java.util.ArrayList;
import java.util.List;

/** 简单分页对象：controller 从请求读取 pageNo，DAO 使用 getOffset() 做 LIMIT 分页 */
public class Page<T> {

    private List<T> data = new ArrayList<>();
    private int pageNo = 1;
    private int pageSize = 10;
    private int total = 0;

    public Page() {
    }

    public Page(int pageNo, int pageSize) {
        this.pageNo = Math.max(1, pageNo);
        this.pageSize = Math.min(50, Math.max(1, pageSize));
    }

    public int getOffset() {
        return (pageNo - 1) * pageSize;
    }

    public int getTotalPages() {
        return (int) Math.ceil((double) total / pageSize);
    }

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = Math.max(1, pageNo);
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = Math.min(50, Math.max(1, pageSize));
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
