package com.example.luanvan.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false, unique = true)
    private String name;
    @OneToMany(mappedBy = "category")
    private List<SubCategory> subCategories = new ArrayList<SubCategory>();

    public Category() {
    }

    public int getId() {
        return id;
    }

    public void setId(int sportId) {
        this.id = sportId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<SubCategory> getSubCategories() {
        return subCategories;
    }

    public void setSubCategories(List<SubCategory> categories) {
        this.subCategories = categories;
    }
}
