package com.example.luanvan.repository;

import com.example.luanvan.entity.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubCategoryRepository extends JpaRepository<SubCategory, Integer> {
    boolean existsByNameIgnoreCaseAndCategoryId(String name, int categoryId);
    List<SubCategory> findByCategoryId(int categoryId);
    boolean existsByCategoryId(int categoryId);
}
