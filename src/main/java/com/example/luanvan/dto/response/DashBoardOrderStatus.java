package com.example.luanvan.dto.response;

import com.example.luanvan.enums.OrderStatus;

public class DashBoardOrderStatus {
    private OrderStatus orderStatus;
    private Long totalOrders;

    public DashBoardOrderStatus() {
    }

    public DashBoardOrderStatus(OrderStatus orderStatus, Long totalOrders) {
        this.orderStatus = orderStatus;
        this.totalOrders = totalOrders;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Long getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Long totalOrders) {
        this.totalOrders = totalOrders;
    }
}
