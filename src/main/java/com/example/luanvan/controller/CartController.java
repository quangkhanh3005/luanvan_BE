package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CartRequest;
import com.example.luanvan.dto.request.UpdateCartRequestDTO;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.dto.response.CartResponseDTO;
import com.example.luanvan.entity.Cart;
import com.example.luanvan.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/carts")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }
    @PostMapping("/add")
    public ResponseEntity<?> addItemToCart(@RequestBody CartRequest cartRequest, @AuthenticationPrincipal Jwt jwt) {
        try {
            Integer userId = Integer.parseInt(jwt.getClaim("userId").toString());
            cartService.addCartItem(cartRequest, userId);
            ApiResponse<?> response= ApiResponse.success(null,"Thêm vào giỏ hàng thành công");
            return ResponseEntity.ok(response);
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return ResponseEntity.ok(response);
        }
        catch (IllegalArgumentException  exception){
            ApiResponse<?> response=ApiResponse.error(exception.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping()
    public ResponseEntity<?> getAllCarts(@AuthenticationPrincipal Jwt jwt){
        try {
            Integer userId = Integer.parseInt(jwt.getClaim("userId").toString());
            CartResponseDTO data=cartService.getCart(userId);
            ApiResponse<?> response= ApiResponse.success(data,"Lấy dữ liệu giỏ hàng thành công");
            return ResponseEntity.ok(response);
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return ResponseEntity.ok(response);
        }
    }
    @PutMapping("/{cartItemId}")
    public ResponseEntity<?> updateCartItem(@PathVariable int cartItemId, @RequestBody UpdateCartRequestDTO cartRequest, @AuthenticationPrincipal Jwt jwt){
        try {
            Integer userId = Integer.parseInt(jwt.getClaim("userId").toString());
            cartService.updateCart(cartRequest,cartItemId,userId);
            return ResponseEntity.ok().build();
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        catch (IllegalArgumentException  exception){
            ApiResponse<?> response=ApiResponse.error(exception.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<?> deleteCartItem(@PathVariable int cartItemId, @AuthenticationPrincipal Jwt jwt){
        try {
            Integer userId = Integer.parseInt(jwt.getClaim("userId").toString());
            cartService.deleteCart(userId,cartItemId);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        catch (SecurityException  exception){
            ApiResponse<?> response=ApiResponse.error(exception.getMessage());
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
        }
    }
}
