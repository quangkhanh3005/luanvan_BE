package com.example.luanvan.service;

import com.example.luanvan.dto.request.CartRequest;
import com.example.luanvan.dto.request.UpdateCartRequestDTO;
import com.example.luanvan.dto.response.CartItemResponseDTO;
import com.example.luanvan.dto.response.CartResponseDTO;
import com.example.luanvan.dto.response.ProductResponseDTO;
import com.example.luanvan.dto.response.VariantItemResponse;
import com.example.luanvan.entity.*;
import com.example.luanvan.mapper.ProductMapper;
import com.example.luanvan.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository productVariantRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductMapper productMapper;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, UserRepository userRepository, ProductVariantRepository productVariantRepository, ProductImageRepository productImageRepository, ProductMapper productMapper) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productVariantRepository = productVariantRepository;
        this.productImageRepository = productImageRepository;
        this.productMapper = productMapper;
    }
    @Transactional
    public void addCartItem(CartRequest cartRequest, Integer userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        Cart cart=cartRepository.findByUserId(userId);
        if(cart==null) {
            Cart newCart=new Cart();
            newCart.setUser(user);
            cart=cartRepository.save(newCart);
        }
        if (cartRequest.getQuantity() <= 0) {
            throw new IllegalArgumentException("Số lượng sản phẩm phải lớn hơn 0");
        }
        ProductVariant productVariant=productVariantRepository.findById(cartRequest.getVariantId()).orElseThrow(()->new NoSuchElementException("Không tìm thấy Biến Thể"));

        if (!productVariant.getProduct().isActive()) {
            throw new IllegalArgumentException("Sản phẩm này đã ngừng kinh doanh");
        }
        if(productVariant.getQuantity()<1){
            throw new IllegalArgumentException("Sản phẩm này hiện đã hết hàng");
        }
        CartItem cartItem=cartItemRepository.findByProductVariantIdAndCartId(productVariant.getId(),cart.getId());
        if(cartItem!=null) {
            int totalQuantity=cartItem.getQuantity()+cartRequest.getQuantity();
            if (totalQuantity>productVariant.getQuantity()) {
                throw new IllegalArgumentException("Số lượng sản phẩm này chỉ còn "+productVariant.getQuantity());
            }
            cartItem.setQuantity(totalQuantity);
            cartItemRepository.save(cartItem);
        }
        else {
            CartItem newCartItem=new CartItem();
            int quantity=cartRequest.getQuantity();
            if (quantity>productVariant.getQuantity()) {
                throw new IllegalArgumentException("Số lượng sản phẩm này chỉ còn "+productVariant.getQuantity());
            }
            newCartItem.setCart(cart);
            newCartItem.setProductVariant(productVariant);
            newCartItem.setQuantity(quantity);
            cartItemRepository.save(newCartItem);
        }
    }
    public CartResponseDTO getCart(Integer userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        Cart cart = cartRepository.findByUserId(user.getId());
        if (cart==null){
            cart=new Cart();
            cart.setUser(user);
            cartRepository.save(cart);
        }
        CartResponseDTO cartResponseDTO = new CartResponseDTO();
        List<CartItemResponseDTO> cartItemResponseDTOList = new ArrayList<>();
        List<CartItem> cartItemList = cart.getCartItems();
        for (CartItem cartItem : cartItemList) {
            CartItemResponseDTO cartItemResponseDTO = new CartItemResponseDTO();
            ProductVariant variant = cartItem.getProductVariant();
            int maxQuantity = variant.getQuantity();
            Product product = variant.getProduct();
            ProductResponseDTO productResponse = productMapper.toProductResponseDTO(product);
            ProductImage productImage = product.getImages().get(0);
            productResponse.setImage(productImage.getImageUrl());
            VariantItemResponse variantItemResponse = new VariantItemResponse();
            variantItemResponse.setMaxQuantity(maxQuantity);
            variantItemResponse.setId(variant.getId());
            variantItemResponse.setSizeName(variant.getSize().getName());
            cartItemResponseDTO.setId(cartItem.getId());
            cartItemResponseDTO.setQuantity(cartItem.getQuantity());
            cartItemResponseDTO.setProduct(productResponse);
            cartItemResponseDTO.setVariant(variantItemResponse);
            cartItemResponseDTOList.add(cartItemResponseDTO);
        }
        cartResponseDTO.setCartItems(cartItemResponseDTOList);
        return cartResponseDTO;
    }
    @Transactional
    public void updateCart(UpdateCartRequestDTO request, int cartItemId, int userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        if (request.getQuantity()<1){
            throw new IllegalArgumentException("Không thể để số lượng là 0");
        }
        CartItem cartItem=cartItemRepository.findById(cartItemId).orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm trong giỏ"));
        ProductVariant productVariant=cartItem.getProductVariant();
        if (!productVariant.getProduct().isActive()) {
            throw new IllegalArgumentException("Sản phẩm đã dừng kinh doanh");
        }
        if(request.getQuantity()>productVariant.getQuantity()){
            throw new IllegalArgumentException("Số lượng sản phẩm chỉ còn "+productVariant.getQuantity());
        }
        cartItem.setQuantity(request.getQuantity());
        cartItem.setProductVariant(productVariant);
        cartItemRepository.save(cartItem);
    }
    @Transactional
    public void deleteCart(int userId, int cartItemId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        CartItem cartItem=cartItemRepository.findById(cartItemId).orElseThrow(() -> new NoSuchElementException("Không tìm thấy sản phẩm trong giỏ"));
        if(cartItem.getCart().getUser().getId()!=userId){
            throw new SecurityException("Bạn không được xóa giỏ hàng của người khác");
        }
        cartItemRepository.delete(cartItem);
    }
}
