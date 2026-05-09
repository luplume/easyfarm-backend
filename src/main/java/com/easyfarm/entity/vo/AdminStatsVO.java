package com.easyfarm.entity.vo;

public class AdminStatsVO {
    
    private Long totalTransactionAmount;
    
    private Integer todayOrders;
    
    private Integer activeFarmers;
    
    private Integer pendingFarmers;

    public AdminStatsVO() {
    }

    public AdminStatsVO(Long totalTransactionAmount, Integer todayOrders, Integer activeFarmers, Integer pendingFarmers) {
        this.totalTransactionAmount = totalTransactionAmount;
        this.todayOrders = todayOrders;
        this.activeFarmers = activeFarmers;
        this.pendingFarmers = pendingFarmers;
    }

    public Long getTotalTransactionAmount() {
        return totalTransactionAmount;
    }

    public void setTotalTransactionAmount(Long totalTransactionAmount) {
        this.totalTransactionAmount = totalTransactionAmount;
    }

    public Integer getTodayOrders() {
        return todayOrders;
    }

    public void setTodayOrders(Integer todayOrders) {
        this.todayOrders = todayOrders;
    }

    public Integer getActiveFarmers() {
        return activeFarmers;
    }

    public void setActiveFarmers(Integer activeFarmers) {
        this.activeFarmers = activeFarmers;
    }

    public Integer getPendingFarmers() {
        return pendingFarmers;
    }

    public void setPendingFarmers(Integer pendingFarmers) {
        this.pendingFarmers = pendingFarmers;
    }
}