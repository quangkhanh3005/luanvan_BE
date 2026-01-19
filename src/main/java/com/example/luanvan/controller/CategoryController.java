package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CategoryRequestDTO;
import com.example.luanvan.dto.response.*;
import com.example.luanvan.service.CategoryService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class CategoryController {
    private final CategoryService categoryService;
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("/admin/categories")
    public ResponseEntity<?> addCategory(@RequestBody CategoryRequestDTO categoryCreate) {
        try {
            CategoryDetailDTO categoryDTO= categoryService.createCategory(categoryCreate);
            ApiResponse<CategoryDetailDTO> response=ApiResponse.success(categoryDTO,"Tạo danh mục thành công");
            return new ResponseEntity<>(response,HttpStatus.CREATED);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }
    }
    @DeleteMapping("/admin/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable int id) {
        try {
            categoryService.deleteCategory(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/categories/{id}")
    public ResponseEntity<?> getCategory(@PathVariable int id) {
        CategoryResponseDTO categoryDTO= categoryService.getCategoryDTO(id);
        return new ResponseEntity<>(categoryDTO,HttpStatus.OK);
    }
    @PutMapping("/admin/categories/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable int id, @RequestBody CategoryRequestDTO request) {
        try {
            CategoryDetailDTO categoryDTO= categoryService.updateCategory(id, request);
            ApiResponse<CategoryDetailDTO> response=ApiResponse.success(categoryDTO,"Sửa danh mục thành công");
            return new ResponseEntity<>(response,HttpStatus.OK);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }catch (DataIntegrityViolationException dive){
            ApiResponse<?> response=ApiResponse.error(dive.getMessage());
            return new ResponseEntity<>(response,HttpStatus.CONFLICT);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/admin/categories")
    public ResponseEntity<?> getAdminCategories() {
        List<CategoryDetailDTO> responseDTOS= categoryService.getAllCategories();
        ApiResponse<List<CategoryDetailDTO>> response= ApiResponse.success(responseDTOS,"Thành Công");
        return new ResponseEntity<>(response,HttpStatus.OK);
    }
    @GetMapping("/categories/products")
    public ResponseEntity<?> getCategoryProducts() {
        List<CategoryWithProductDTO> responseDTOS= categoryService.getCategoryWithProduct();
        ApiResponse<List<CategoryWithProductDTO>> response= ApiResponse.success(responseDTOS,"Thành Công");
        return new ResponseEntity<>(response,HttpStatus.OK);
    }
    @GetMapping("/categories/sub-categories")
    public ResponseEntity<?> getCategoryWithSubCategories() {
        List<CategoryDetailDTO> data= categoryService.getCategoryWithSubCategory();
        ApiResponse<List<CategoryDetailDTO>> response=ApiResponse.success(data,"Thành Công");
        return new ResponseEntity<>(response,HttpStatus.OK);
    }
    @GetMapping("/categories/{id}/products")
    public ResponseEntity<?> getCategoryProducts(@PathVariable int id,
                                              @RequestParam (required = false) Integer subCategoryId,
                                              @RequestParam (required = false) Integer minPrice,
                                              @RequestParam (required = false) Integer maxPrice) {
        try {
            CategoryWithProductDTO data= categoryService.getCategoryWithProductDTO(id, subCategoryId,minPrice,maxPrice);
            ApiResponse<CategoryWithProductDTO> response=ApiResponse.success(data,"Thành Công");
            return new ResponseEntity<>(response,HttpStatus.OK);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }

    }
}
