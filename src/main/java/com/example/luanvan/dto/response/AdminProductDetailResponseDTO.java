package com.example.luanvan.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class AdminProductDetailResponseDTO {
    private int id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private boolean isActive;
    private SubCategorySimpleDTO subCategory;
    private CategoryResponseDTO category;
    private int price;
    private List<String> images;
    private List<AdminProductVariantResponseDTO> variants;
    public AdminProductDetailResponseDTO() {}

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public List<AdminProductVariantResponseDTO> getVariants() {
        return variants;
    }

    public void setVariants(List<AdminProductVariantResponseDTO> variants) {
        this.variants = variants;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public SubCategorySimpleDTO getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(SubCategorySimpleDTO subCategory) {
        this.subCategory = subCategory;
    }

    public CategoryResponseDTO getCategory() {
        return category;
    }

    public void setCategory(CategoryResponseDTO category) {
        this.category = category;
    }
}
