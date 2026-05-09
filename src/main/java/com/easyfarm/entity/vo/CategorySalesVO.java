package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;

public class CategorySalesVO {
    
    private String categoryName;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#0.00")
    private BigDecimal salesAmount;

    public CategorySalesVO() {
    }

    public CategorySalesVO(String categoryName, BigDecimal salesAmount) {
        this.categoryName = categoryName;
        this.salesAmount = salesAmount;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getSalesAmount() {
        return salesAmount;
    }

    public void setSalesAmount(BigDecimal salesAmount) {
        this.salesAmount = salesAmount;
    }
}
