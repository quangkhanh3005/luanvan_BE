package com.example.luanvan.dto.response;

import java.util.List;

public class AdminProductListResponseDTO {
    private int id;
    private String image;
    private String name;
    private CategoryResponseDTO category;
    private SubCategorySimpleDTO subCategory;
    private int variantCount;
    private int stock;
    private int price;
    private boolean isActive;
    private List<AdminProductVariantResponseDTO> variants;

    public AdminProductListResponseDTO() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CategoryResponseDTO getCategory() {
        return category;
    }

    public void setCategory(CategoryResponseDTO category) {
        this.category = category;
    }

    public SubCategorySimpleDTO getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(SubCategorySimpleDTO subCategory) {
        this.subCategory = subCategory;
    }

    public int getVariantCount() {
        return variantCount;
    }

    public void setVariantCount(int variantCount) {
        this.variantCount = variantCount;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public List<AdminProductVariantResponseDTO> getVariants() {
        return variants;
    }

    public void setVariants(List<AdminProductVariantResponseDTO> variants) {
        this.variants = variants;
    }
}
