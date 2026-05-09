package com.easyfarm.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;

public class AdminStatsVO {
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "#0.00")
    private BigDecimal totalTransactionAmount;
    
    private Integer monthOrders;
    
    private Integer activeFarmers;
    
    private Integer pendingFarmers;

    public AdminStatsVO() {
    }

    public AdminStatsVO(BigDecimal totalTransactionAmount, Integer monthOrders, Integer activeFarmers, Integer pendingFarmers) {
        this.totalTransactionAmount = totalTransactionAmount;
        this.monthOrders = monthOrders;
        this.activeFarmers = activeFarmers;
        this.pendingFarmers = pendingFarmers;
    }

    public BigDecimal getTotalTransactionAmount() {
        return totalTransactionAmount;
    }

    public void setTotalTransactionAmount(BigDecimal totalTransactionAmount) {
        this.totalTransactionAmount = totalTransactionAmount;
    }

    public Integer getMonthOrders() {
        return monthOrders;
    }

    public void setMonthOrders(Integer monthOrders) {
        this.monthOrders = monthOrders;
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
