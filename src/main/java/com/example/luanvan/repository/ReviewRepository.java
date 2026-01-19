package com.example.luanvan.repository;

import com.example.luanvan.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findAllByProductIdOrderByCreatedAtDesc(int productId);
    boolean existsByProductIdAndUserId(int productId, int userId);

}
