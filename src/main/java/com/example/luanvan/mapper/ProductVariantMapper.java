package com.example.luanvan.mapper;

import com.example.luanvan.dto.response.AdminProductVariantResponseDTO;
import com.example.luanvan.entity.ProductVariant;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductVariantMapper {
    AdminProductVariantResponseDTO toProductVariantResponseDTO(ProductVariant productVariant);

}
