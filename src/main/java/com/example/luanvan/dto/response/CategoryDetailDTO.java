package com.example.luanvan.dto.response;

import java.util.List;

public class CategoryDetailDTO {
    private int id;
    private String name;
    private List<SubCategorySimpleDTO> subCategories;

    public CategoryDetailDTO() {}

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

    public List<SubCategorySimpleDTO> getSubCategories() {
        return subCategories;
    }

    public void setSubCategories(List<SubCategorySimpleDTO> subCategories) {
        this.subCategories = subCategories;
    }
}
