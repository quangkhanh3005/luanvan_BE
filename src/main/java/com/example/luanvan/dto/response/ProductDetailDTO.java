package com.example.luanvan.dto.response;

import java.util.List;

public class ProductDetailDTO {
    private int id;
    private String name;
    private String description;
    private int price;
    private boolean isActive;
    private List<String> images;
    private List<VariantItemResponse> variants;
    private SubCategorySimpleDTO subCategory;
    private CategoryResponseDTO category;
    public ProductDetailDTO() {
    }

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

    public List<VariantItemResponse> getVariants() {
        return variants;
    }

    public void setVariants(List<VariantItemResponse> variants) {
        this.variants = variants;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }


    public CategoryResponseDTO getCategory() {
        return category;
    }

    public void setCategory(CategoryResponseDTO category) {
        this.category = category;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public SubCategorySimpleDTO getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(SubCategorySimpleDTO subCategory) {
        this.subCategory = subCategory;
    }
}
