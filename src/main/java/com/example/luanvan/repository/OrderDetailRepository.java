package com.example.luanvan.repository;

import com.example.luanvan.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Integer> {
    boolean existsByVariant_Product_Id(int id);
    boolean existsByVariant_Id(int id);
}
