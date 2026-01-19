package com.example.luanvan.mapper;

import com.example.luanvan.dto.request.CreateProductRequestDTO;
import com.example.luanvan.dto.response.*;
import com.example.luanvan.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {ProductVariantMapper.class})
public interface ProductMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "subCategory", ignore = true)
    @Mapping(target = "variants", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "images", ignore = true)
    Product toEntity(CreateProductRequestDTO createProductRequestDTO);
    CreateProductResponseDTO toCreateProductResponseDTO(Product product);

    @Mapping(target = "variantCount", ignore = true)
    @Mapping(target = "stock", ignore = true)
    @Mapping(target = "image", ignore = true)
    AdminProductListResponseDTO toAdminProductListResponseDTO(Product product);

    @Mapping(target = "images",ignore = true)
    @Mapping(target = "variants",ignore = true)
    @Mapping(target = "price", ignore = false)
    AdminProductDetailResponseDTO toAdminProductDetailResponseDTO(Product product);
    @Mapping(target = "image",ignore = true)
    ProductResponseDTO toProductResponseDTO(Product product);
}
