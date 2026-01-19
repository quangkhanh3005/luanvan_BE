package com.example.luanvan.dto.response;

public class RevenueMonth {
    Integer month;
    Long revenue;

    public RevenueMonth() {
    }

    public RevenueMonth(Integer month, Long revenue) {
        this.month = month;
        this.revenue = revenue;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Long getRevenue() {
        return revenue;
    }

    public void setRevenue(Long revenue) {
        this.revenue = revenue;
    }
}
