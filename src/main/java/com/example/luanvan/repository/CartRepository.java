package com.example.luanvan.repository;

import com.example.luanvan.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    boolean existsByUserId(int userId);
    Cart findByUserId(int userId);
}
