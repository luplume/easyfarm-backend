package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;

public class FarmerStatsVO {
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#0.00")
    private BigDecimal monthSales;
    
    private Integer monthOrders;
    
    private Integer pendingOrders;
    
    private Integer onSaleProducts;

    public FarmerStatsVO() {
    }

    public FarmerStatsVO(BigDecimal monthSales, Integer monthOrders, Integer pendingOrders, Integer onSaleProducts) {
        this.monthSales = monthSales;
        this.monthOrders = monthOrders;
        this.pendingOrders = pendingOrders;
        this.onSaleProducts = onSaleProducts;
    }

    public BigDecimal getMonthSales() {
        return monthSales;
    }

    public void setMonthSales(BigDecimal monthSales) {
        this.monthSales = monthSales;
    }

    public Integer getMonthOrders() {
        return monthOrders;
    }

    public void setMonthOrders(Integer monthOrders) {
        this.monthOrders = monthOrders;
    }

    public Integer getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(Integer pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public Integer getOnSaleProducts() {
        return onSaleProducts;
    }

    public void setOnSaleProducts(Integer onSaleProducts) {
        this.onSaleProducts = onSaleProducts;
    }
}
