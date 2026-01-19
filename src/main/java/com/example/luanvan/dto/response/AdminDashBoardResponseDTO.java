package com.example.luanvan.dto.response;

public class AdminDashBoardResponseDTO {
    private int revenueToday;
    private int totalRevenue;
    private int pendingOrders;
    private int totalProducts;
    public AdminDashBoardResponseDTO() {}

    public int getRevenueToday() {
        return revenueToday;
    }

    public void setRevenueToday(int revenueToday) {
        this.revenueToday = revenueToday;
    }

    public int getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(int totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public int getPendingOrders() {
        return pendingOrders;
    }

    public void setPendingOrders(int pendingOrders) {
        this.pendingOrders = pendingOrders;
    }

    public int getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(int totalProducts) {
        this.totalProducts = totalProducts;
    }
}
