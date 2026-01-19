package com.example.luanvan.dto.request;

import java.util.List;

public class CreateProductRequestDTO {
    private String name;
    private String description;
    private Integer subCategoryId;
    private Integer price;
    private List<CreateProductVariantRequestDTO> variants;

    public CreateProductRequestDTO() {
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

    public Integer getSubCategoryId() {
        return subCategoryId;
    }

    public void setSubCategoryId(Integer subCategoryId) {
        this.subCategoryId = subCategoryId;
    }

    public List<CreateProductVariantRequestDTO> getVariants() {
        return variants;
    }

    public void setVariants(List<CreateProductVariantRequestDTO> variants) {
        this.variants = variants;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }
}
