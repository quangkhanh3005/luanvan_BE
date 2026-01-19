package com.example.luanvan.dto.request;

public class UpdateSubCategoryRequest {
    private String name;
    public UpdateSubCategoryRequest() {}
    public UpdateSubCategoryRequest(String name) {
        this.name = name;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
}
