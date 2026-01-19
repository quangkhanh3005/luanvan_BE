package com.example.luanvan.dto.response;

import java.util.List;

public class CartResponseDTO {

    private List<CartItemResponseDTO> cartItems;

    public CartResponseDTO() {
    }


    public List<CartItemResponseDTO> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItemResponseDTO> cartItems) {
        this.cartItems = cartItems;
    }
}
