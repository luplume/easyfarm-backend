package com.easyfarm.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果VO
 * @author luplume
 * @since 2026-01-26
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageVO<T> {
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 当前页码
     */
    private Long page;
    
    /**
     * 每页显示条数
     */
    private Long size;
    
    /**
     * 总页数
     */
    private Long pages;

    /**
     * 当前页记录列表
     */
    private List<T> items;
}
