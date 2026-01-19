package com.example.luanvan.mapper;

import com.example.luanvan.dto.request.CategoryRequestDTO;
import com.example.luanvan.dto.response.CategoryDetailDTO;
import com.example.luanvan.dto.response.CategoryResponseDTO;
import com.example.luanvan.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    @Mapping(target = "subCategories", source = "subCategories")
    CategoryDetailDTO categoryToCategoryDetail(Category category);
    List<CategoryDetailDTO> categoryListToCategoryDetailDTOList(List<Category> categoryList);
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "subCategories", ignore = true)
    Category toEntity(CategoryRequestDTO categoryRequestDTO);

    CategoryResponseDTO categoryToCategoryResponseDTO(Category category);

}
