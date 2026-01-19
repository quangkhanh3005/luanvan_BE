package com.example.luanvan.service;

import com.example.luanvan.dto.request.CategoryRequestDTO;
import com.example.luanvan.dto.response.*;
import com.example.luanvan.entity.*;
import com.example.luanvan.mapper.CategoryMapper;
import com.example.luanvan.mapper.ProductMapper;
import com.example.luanvan.repository.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;


@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final SubCategoryRepository subCategoryRepository;
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final ProductImageRepository productImageRepository;

    public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper, SubCategoryRepository subCategoryRepository, ProductRepository productRepository, ProductMapper productMapper, ProductImageRepository productImageRepository) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
        this.subCategoryRepository = subCategoryRepository;
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.productImageRepository = productImageRepository;
    }
    public CategoryDetailDTO createCategory(CategoryRequestDTO dto) {
        String nameDTO = dto.getName().trim();
        if (nameDTO.isEmpty()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống!");
        }
        if (categoryRepository.existsByNameIgnoreCase(nameDTO)) {
            throw new IllegalArgumentException("Tên danh mục đã tồn tại!");
        }
        Category category = categoryMapper.toEntity(dto);
        category = categoryRepository.save(category);
        return categoryMapper.categoryToCategoryDetail(category);
    }
    public Category getCategory(int id) {
        return categoryRepository.findById(id).orElseThrow(()-> new NoSuchElementException("Không tìm thấy danh mục " +id));
    }
    public CategoryResponseDTO getCategoryDTO(int id) {
        Category category = getCategory(id);
        return categoryMapper.categoryToCategoryResponseDTO(category);
    }
    public void deleteCategory(int id) {
        Category category = getCategory(id);
        boolean checkCategory= subCategoryRepository.existsByCategoryId(category.getId());
        if(checkCategory) {
            throw new IllegalArgumentException("Danh mục có loại sản phẩm không được xóa");
        }
        categoryRepository.delete(category);
    }
    public List<CategoryDetailDTO> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        List<CategoryDetailDTO> categoryDTOS = new ArrayList<>();
        for (Category category : categories) {
            categoryDTOS.add(categoryMapper.categoryToCategoryDetail(category));
        }
        return categoryDTOS;
    }
    public CategoryDetailDTO updateCategory(int categoryId, CategoryRequestDTO dto) {
        Category category = getCategory(categoryId);
        String nameDTO = dto.getName().trim();
        if (nameDTO.isEmpty()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống!");
        }
        if(!nameDTO.equals(category.getName())) {
            if(categoryRepository.existsByNameIgnoreCase(nameDTO)) {
                throw new IllegalArgumentException("Tên danh mục đã tồn tại!");
            }
            category.setName(nameDTO);
        }
        Category updatedCategory = categoryRepository.save(category);
        return categoryMapper.categoryToCategoryDetail(updatedCategory);
    }

    public List<CategoryWithProductDTO> getCategoryWithProduct() {
        List<Category> categories = categoryRepository.findAll();
        List<CategoryWithProductDTO> categoryDTOS = new ArrayList<>();
        Pageable pageable= PageRequest.of(0, 10);
        for (Category category : categories) {
            CategoryWithProductDTO categoryWithProductDTO =new CategoryWithProductDTO();
            List<Product> products = productRepository.findBySubCategory_Category_Id(category.getId(), pageable);
            if(products.isEmpty()) {
                continue;
            }
            categoryWithProductDTO.setId(category.getId());
            categoryWithProductDTO.setName(category.getName());
            List<ProductResponseDTO> productResponseDTOS = new ArrayList<>();
            for (Product product : products) {
                ProductResponseDTO productResponseDTO=productMapper.toProductResponseDTO(product);
                ProductImage productImage= product.getImages().get(0);
                productResponseDTO.setImage(productImage.getImageUrl());
                productResponseDTOS.add(productResponseDTO);
            }
            categoryWithProductDTO.setProducts(productResponseDTOS);
            categoryDTOS.add(categoryWithProductDTO);
        }
        return categoryDTOS;
    }
    public List<CategoryDetailDTO> getCategoryWithSubCategory() {
        List<Category> categories = categoryRepository.findAll();
        List<CategoryDetailDTO> categoryDTOS = categoryMapper.categoryListToCategoryDetailDTOList(categories);
        return categoryDTOS;
    }
    public CategoryWithProductDTO getCategoryWithProductDTO(int id, Integer subCategoryId, Integer minPrice, Integer maxPrice) {
        Category category = getCategory(id);
        CategoryWithProductDTO categoryWithProductDTO =new CategoryWithProductDTO();
        categoryWithProductDTO.setId(category.getId());
        categoryWithProductDTO.setName(category.getName());
        List<Product> products = productRepository.findByFilterCategoryId(category.getId(),subCategoryId,minPrice,maxPrice);
        List<ProductResponseDTO> productResponseDTOS = new ArrayList<>();
        for (Product product : products) {
            ProductResponseDTO productResponseDTO=productMapper.toProductResponseDTO(product);
            ProductImage productImage= product.getImages().get(0);
            productResponseDTO.setImage(productImage.getImageUrl());
            productResponseDTOS.add(productResponseDTO);
        }
        categoryWithProductDTO.setProducts(productResponseDTOS);
        return categoryWithProductDTO;
    }
}
