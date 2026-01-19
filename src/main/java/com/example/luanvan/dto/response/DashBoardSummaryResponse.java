package com.example.luanvan.dto.response;

public class DashBoardSummaryResponse {
    long totalUsers;
    long totalProducts;
    long totalOrders;
    int totalRevenue;
    int revenueToday;
    long totalOrdersPending;

    public DashBoardSummaryResponse(long totalUsers, long totalProducts, long totalOrders, int totalRevenue, int revenueToday, long totalOrdersPending) {
        this.totalUsers = totalUsers;
        this.totalProducts = totalProducts;
        this.totalOrders = totalOrders;
        this.totalRevenue = totalRevenue;
        this.revenueToday = revenueToday;
        this.totalOrdersPending = totalOrdersPending;
    }

    public DashBoardSummaryResponse() {
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(long totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(int totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public int getRevenueToday() {
        return revenueToday;
    }

    public void setRevenueToday(int revenueToday) {
        this.revenueToday = revenueToday;
    }

    public long getTotalOrdersPending() {
        return totalOrdersPending;
    }

    public void setTotalOrdersPending(long totalOrdersPending) {
        this.totalOrdersPending = totalOrdersPending;
    }
}
