package com.example.luanvan.service;

import com.example.luanvan.dto.request.CreateProductVariantRequestDTO;
import com.example.luanvan.dto.request.CreateVariantRequest;
import com.example.luanvan.dto.request.UpdateProductVariantRequestDTO;
import com.example.luanvan.dto.response.AdminProductVariantResponseDTO;
import com.example.luanvan.dto.response.SizeResponseDTO;
import com.example.luanvan.entity.*;
import com.example.luanvan.mapper.ProductVariantMapper;
import com.example.luanvan.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class ProductVariantService {
    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;
    private final SizeRepository sizeRepository;
    private final ProductVariantMapper productVariantMapper;
    private final OrderDetailRepository orderDetailRepository;
    private final CartItemRepository cartItemRepository;

    public ProductVariantService(ProductVariantRepository productVariantRepository, ProductRepository productRepository, SizeRepository sizeRepository, ProductVariantMapper productVariantMapper, OrderDetailRepository orderDetailRepository, CartItemRepository cartItemRepository) {
        this.productVariantRepository = productVariantRepository;
        this.productRepository = productRepository;
        this.sizeRepository = sizeRepository;
        this.productVariantMapper = productVariantMapper;
        this.orderDetailRepository = orderDetailRepository;
        this.cartItemRepository = cartItemRepository;
    }
    public ProductVariant getProductVariant(int id) {
        return productVariantRepository.findById(id).orElseThrow(()->new NoSuchElementException("Không tìm thấy biến thể sản phẩm"));
    }
    public AdminProductVariantResponseDTO create (CreateVariantRequest requestDTO) {
        Product product=productRepository.findById(requestDTO.getProductId()).orElseThrow(()->new NoSuchElementException("Không tìm thấy sản phẩm"));
        int sizeId=requestDTO.getSizeId();
        int quantity=requestDTO.getQuantity();
        if(quantity<0){
            throw new IllegalArgumentException("Không được để số lượng âm");
        }
        Size size=sizeRepository.findById(sizeId).orElseThrow(()->new NoSuchElementException("Không tìm thấy kích cỡ"));
        boolean checkExist=productVariantRepository.existsByProductIdAndSizeId(product.getId(),sizeId);
        if (checkExist){
            throw new IllegalArgumentException("Biến thể này đã tồn tại rồi");
        }
        ProductVariant productVariant= new ProductVariant();
        productVariant.setProduct(product);
        productVariant.setSize(size);
        productVariant.setQuantity(quantity);
        productVariant= productVariantRepository.save(productVariant);
        return productVariantMapper.toProductVariantResponseDTO(productVariant);
    }
    public AdminProductVariantResponseDTO update(int variantId, UpdateProductVariantRequestDTO request){
        ProductVariant variant=getProductVariant(variantId);
        if(request.getQuantity()<0){
            throw new IllegalArgumentException("Không được để số lượng âm");
        }
        variant.setQuantity(request.getQuantity());
        variant =productVariantRepository.save(variant);
        return productVariantMapper.toProductVariantResponseDTO(variant);
    }
    @Transactional
    public void deleteVariant(int variantId){
        ProductVariant variant=getProductVariant(variantId);
        boolean checkExist= orderDetailRepository.existsByVariant_Id(variant.getId());
        if (checkExist){
            throw new IllegalArgumentException("Biến thể này đã có trong đơn hàng nên không thể xóa");
        }
        cartItemRepository.deleteAllByProductVariant_Id(variant.getId());
        productVariantRepository.delete(variant);
    }
}
