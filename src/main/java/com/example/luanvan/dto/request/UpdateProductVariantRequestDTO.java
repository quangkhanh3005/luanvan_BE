package com.example.luanvan.dto.request;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class UpdateProductVariantRequestDTO {
    private int quantity;

    public UpdateProductVariantRequestDTO() {
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }


}
