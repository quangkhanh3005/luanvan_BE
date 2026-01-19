package com.example.luanvan.service;

import com.example.luanvan.dto.request.SubCategoryRequestDTO;
import com.example.luanvan.dto.request.UpdateSubCategoryRequest;
import com.example.luanvan.dto.response.SubCategorySimpleDTO;
import com.example.luanvan.entity.Category;
import com.example.luanvan.entity.SubCategory;
import com.example.luanvan.mapper.SubCategoryMapper;
import com.example.luanvan.repository.SubCategoryRepository;
import com.example.luanvan.repository.ProductRepository;
import com.example.luanvan.repository.CategoryRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SubCategoryService {
    private final SubCategoryRepository subCategoryRepository;
    private final CategoryRepository categoryRepository;
    private final SubCategoryMapper subCategoryMapper;
    private final ProductRepository productRepository;
    public SubCategoryService(SubCategoryRepository subCategoryRepository, CategoryRepository categoryRepository, SubCategoryMapper subCategoryMapper, ProductRepository productRepository) {
        this.subCategoryRepository = subCategoryRepository;
        this.categoryRepository = categoryRepository;
        this.subCategoryMapper = subCategoryMapper;
        this.productRepository = productRepository;
    }
    public SubCategorySimpleDTO createSubCategory(SubCategoryRequestDTO dto) {
        if(dto.getName()==null) {
            throw new IllegalArgumentException("Tên loại sản phẩm không được để trống");
        }
        String subCategoryName = dto.getName().trim();
        if (dto.getCategoryId()==null){
            throw new IllegalArgumentException("Vui lòng chọn danh mục");
        }
        Category category = categoryRepository.findById(dto.getCategoryId()).orElseThrow(
                ()->new IllegalArgumentException("Không tìm thấy danh mục"));
        if (subCategoryRepository.existsByNameIgnoreCaseAndCategoryId(subCategoryName, category.getId())) {
            throw new IllegalArgumentException("Tên loại sản phẩm đã tồn tại ở danh mục này!");
        }
        SubCategory subCategory = subCategoryMapper.toEntity(dto);
        subCategory.setName(subCategoryName);
        subCategory.setCategory(category);
        subCategory = subCategoryRepository.save(subCategory);
        return subCategoryMapper.toSubCategorySimpleDTO(subCategory);
    }
    public SubCategory getCategoryById(int id) {
        return subCategoryRepository.findById(id).orElseThrow(()->new NoSuchElementException("Không tìm thấy loại sản phẩm "+id));
    }
    public SubCategorySimpleDTO updateSubCategory(int id, UpdateSubCategoryRequest dto) {
        SubCategory subCategory =getCategoryById(id);
        String newName = dto.getName().trim();
        int categoryId = subCategory.getCategory().getId();
        if(newName.isEmpty()) {
            throw new IllegalArgumentException("Tên loại sản phẩm không được để trống");
        }
        if (!newName.equals(subCategory.getName())) {
            if (subCategoryRepository.existsByNameIgnoreCaseAndCategoryId(newName, categoryId)) {
                throw new IllegalArgumentException("Tên loại sản phẩm đã tồn tại ở danh mục này!");
            }
            subCategory.setName(newName);
        }
        subCategory = subCategoryRepository.save(subCategory);
        return subCategoryMapper.toSubCategorySimpleDTO(subCategory);
    }
    public List<SubCategorySimpleDTO> getAllSubCategoriesByCategoryId(int categoryId) {
        List<SubCategory> subCategoryList = subCategoryRepository.findByCategoryId(categoryId);
        List<SubCategorySimpleDTO> subCategorySimpleDTOList =new ArrayList<>();
        for (SubCategory subCategory : subCategoryList) {
            subCategorySimpleDTOList.add(subCategoryMapper.toSubCategorySimpleDTO(subCategory));
        }
        return subCategorySimpleDTOList;
    }

    public void deleteSubCategoryById(int id) {
        SubCategory subCategory =getCategoryById(id);
        boolean checkExist=productRepository.existsBySubCategoryId(id);
        if(checkExist) {
            throw  new IllegalArgumentException("Loại sản phẩm đã có sản phẩm nên không thể xóa");
        }
        subCategoryRepository.delete(subCategory);
    }
    public List<SubCategorySimpleDTO> getAllSubCategories() {
        List<SubCategory> subCategoryList = subCategoryRepository.findAll();
        return subCategoryMapper.toSubCategorySimpleDTOs(subCategoryList);

    }
}
