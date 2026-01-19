package com.example.luanvan.dto.request;

public class SubCategoryRequestDTO {
    private String name;
    private Integer categoryId;
    public SubCategoryRequestDTO() {}


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }
}
