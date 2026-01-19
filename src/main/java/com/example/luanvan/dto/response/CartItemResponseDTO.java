package com.example.luanvan.dto.response;

import java.util.List;

public class CartItemResponseDTO {
    private int id;
    private ProductResponseDTO product;
    private int quantity;
    private VariantItemResponse variant;

    public CartItemResponseDTO() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ProductResponseDTO getProduct() {
        return product;
    }

    public void setProduct(ProductResponseDTO product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public VariantItemResponse getVariant() {
        return variant;
    }

    public void setVariant(VariantItemResponse variant) {
        this.variant = variant;
    }
}
