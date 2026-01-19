package com.example.luanvan.dto.response;

import java.util.List;

public class CategoryWithProductDTO {
    private int id;
    private String name;
    private List<ProductResponseDTO> products;
    public CategoryWithProductDTO() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<ProductResponseDTO> getProducts() {
        return products;
    }

    public void setProducts(List<ProductResponseDTO> products) {
        this.products = products;
    }
}
