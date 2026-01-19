package com.example.luanvan.repository;

import com.example.luanvan.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Integer> {
    void deleteAllByProductId(int productId);
}
