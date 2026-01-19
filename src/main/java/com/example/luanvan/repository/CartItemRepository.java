package com.example.luanvan.repository;

import com.example.luanvan.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Integer> {
    CartItem findByProductVariantIdAndCartId(int productVariantId,int cartId);
    List<CartItem> findByCartId(int cartId);
    CartItem findByCartIdAndProductVariantId(int cartId,int productVariantId);
    void deleteAllByProductVariant_Product_Id(int productId);
    void deleteAllByProductVariant_Id(int productVariantId);
}
