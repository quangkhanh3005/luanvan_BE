package com.example.luanvan.dto.response;

public class SubCategorySimpleDTO {
    private int id;
    private String name;
    public SubCategorySimpleDTO(){}

    public SubCategorySimpleDTO(int id, String name) {
        this.id = id;
        this.name = name;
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
}
