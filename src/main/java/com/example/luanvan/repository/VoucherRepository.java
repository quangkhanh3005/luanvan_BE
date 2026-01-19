package com.example.luanvan.repository;

import com.example.luanvan.entity.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Integer> {
    Optional<Voucher> findVoucherByCode(String code);
    boolean existsVoucherByCodeIgnoreCase(String code);
}
