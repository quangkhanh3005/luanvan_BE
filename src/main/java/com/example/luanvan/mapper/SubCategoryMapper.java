package com.example.luanvan.mapper;

import com.example.luanvan.dto.request.SubCategoryRequestDTO;
import com.example.luanvan.dto.response.SubCategorySimpleDTO;
import com.example.luanvan.entity.SubCategory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SubCategoryMapper {
    SubCategorySimpleDTO toSubCategorySimpleDTO(SubCategory subCategory);
    List<SubCategorySimpleDTO> toSubCategorySimpleDTOs(List<SubCategory> subCategoryList);
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    SubCategory toEntity(SubCategoryRequestDTO subCategoryRequestDTO);
}
