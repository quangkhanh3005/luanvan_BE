package com.example.luanvan.repository;

import com.example.luanvan.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Integer> {
    boolean existsByProductIdAndSizeId(int productId, int sizeId);
    boolean existsBySizeId(int sizeId);
    List<ProductVariant> findByProductId(int productId);
    List<ProductVariant> findByProductIdOrderBySizeIdAsc(int productId);
    void deleteAllByProductId(int productId);
}
