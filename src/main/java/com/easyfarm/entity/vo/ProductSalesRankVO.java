package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;

public class ProductSalesRankVO {
    
    private Integer rank;
    
    private String productName;
    
    private Integer salesCount;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#0.00")
    private BigDecimal revenue;

    public ProductSalesRankVO() {
    }

    public ProductSalesRankVO(Integer rank, String productName, Integer salesCount, BigDecimal revenue) {
        this.rank = rank;
        this.productName = productName;
        this.salesCount = salesCount;
        this.revenue = revenue;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getSalesCount() {
        return salesCount;
    }

    public void setSalesCount(Integer salesCount) {
        this.salesCount = salesCount;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public void setRevenue(BigDecimal revenue) {
        this.revenue = revenue;
    }
}
