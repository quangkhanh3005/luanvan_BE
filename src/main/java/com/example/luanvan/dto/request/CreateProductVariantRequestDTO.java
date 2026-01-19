package com.example.luanvan.dto.request;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class CreateProductVariantRequestDTO {
    private int sizeId;
    private int quantity;

    public CreateProductVariantRequestDTO() {
    }

    public int getSizeId() {
        return sizeId;
    }

    public void setSizeId(int sizeId) {
        this.sizeId = sizeId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
