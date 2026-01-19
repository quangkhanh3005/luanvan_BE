package com.example.luanvan.dto.response;

public class AdminProductVariantResponseDTO {
    private int id;
    private int quantity;
    private SizeResponseDTO size;

    public AdminProductVariantResponseDTO() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public SizeResponseDTO getSize() {
        return size;
    }

    public void setSize(SizeResponseDTO size) {
        this.size = size;
    }
}
