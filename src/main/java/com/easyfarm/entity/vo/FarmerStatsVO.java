package com.easyfarm.entity.vo;

public class FarmerStatsVO {
    
    private Long todaySales;
    
    private Integer todayOrders;
    
    private Integer pendingOrders;
    
    private Integer onSaleProducts;

    public FarmerStatsVO() {
    }

    public FarmerStatsVO(Long todaySales, Integer todayOrders, Integer pendingOrders, Integer onSaleProducts) {
        this.todaySales = todaySales;
        this.todayOrders = todayOrders;
        this.pendingOrders = pendingOrders;
        this.onSaleProducts = onSaleProducts;
    }

    public Long getTodaySales() {
        return todaySales;
    }

    public void setTodaySales(Long todaySales) {
        this.todaySales = todaySales;
    }

    public Integer getTodayOrders() {
        return todayOrders;
    }

    public void setTodayOrders(Integer todayOrders) {
        this.todayOrders = todayOrders;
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