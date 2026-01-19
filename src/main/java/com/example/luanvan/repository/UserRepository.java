package com.example.luanvan.repository;

import com.example.luanvan.entity.User;
import com.example.luanvan.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    User findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findAllByRole(UserRole role);
    boolean existsByPhone(String newPhone);
    long countByRole(UserRole role);
}
