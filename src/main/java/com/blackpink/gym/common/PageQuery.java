package com.blackpink.gym.common;

import lombok.Data;

/**
 * 分页查询请求参数
 */
@Data
public class PageQuery {
    
    private Integer current = 1; // 当前页
    private Integer size = 10;   // 每页大小
    
    // 添加带参数的构造器
    public PageQuery() {
    }
    
    public PageQuery(Integer current, Integer size) {
        this.current = current;
        this.size = size;
    }
    
    // 计算偏移量
    public Integer getOffset() {
        return (current - 1) * size;
    }
    
    public void setCurrent(Integer current) {
        this.current = current;
    }
    
    public void setSize(Integer size) {
        this.size = size;
    }
    
    public Integer getCurrent() {
        return current;
    }
    
    public Integer getSize() {
        return size;
    }
} 