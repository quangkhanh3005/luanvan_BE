package com.example.luanvan.dto.request;

public class UpdateCartRequestDTO {
    private int quantity;

    public UpdateCartRequestDTO(int quantity) {
        this.quantity = quantity;
    }

    public UpdateCartRequestDTO() {
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
