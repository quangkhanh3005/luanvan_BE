package com.example.luanvan.controller;

import com.example.luanvan.dto.request.SubCategoryRequestDTO;
import com.example.luanvan.dto.request.UpdateSubCategoryRequest;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.dto.response.SubCategorySimpleDTO;
import com.example.luanvan.service.SubCategoryService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SubCategoryController {
    private final SubCategoryService subCategoryService;
    public SubCategoryController(SubCategoryService subCategoryService) {
        this.subCategoryService = subCategoryService;
    }
    @PostMapping("/admin/sub-categories")
    public ResponseEntity<?> createSubCategory(@RequestBody SubCategoryRequestDTO request) {
        try {
            SubCategorySimpleDTO dto = subCategoryService.createSubCategory(request);
            ApiResponse<SubCategorySimpleDTO> response=ApiResponse.success(dto,"Tạo loại sản phẩm thành công");
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }
        catch (IllegalArgumentException e) {
            ApiResponse<?> response= ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        catch (DataIntegrityViolationException dive){
            ApiResponse<?> response= ApiResponse.error(dive.getMessage());
            return new ResponseEntity<>(response, HttpStatus.CONFLICT); 
        }
    }
    @PutMapping("/admin/sub-categories/{id}")
    public ResponseEntity<?> updateSubCategory(@PathVariable int id, @RequestBody UpdateSubCategoryRequest request) {
        try {
            SubCategorySimpleDTO data= subCategoryService.updateSubCategory(id, request);
            ApiResponse<SubCategorySimpleDTO> response=ApiResponse.success(data,"Sửa loại sản phẩm thành công");
            return ResponseEntity.ok(response);
        }
        catch (IllegalArgumentException e) {
            ApiResponse<?> response= ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/sub-categories/category/{categoryId}")
    public ResponseEntity<?> getAllSubCategoryByCategory(@PathVariable int categoryId) {
        List<SubCategorySimpleDTO> dtos= subCategoryService.getAllSubCategoriesByCategoryId(categoryId);
        ApiResponse<List<SubCategorySimpleDTO>> response= ApiResponse.success(dtos,"Thành Công");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    @DeleteMapping("/admin/sub-categories/{id}")
    public ResponseEntity<?> deleteSubCategory(@PathVariable int id) {
        try {
            subCategoryService.deleteSubCategoryById(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        catch (IllegalArgumentException e) {
            ApiResponse<?> response= ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/sub-categories")
    public ResponseEntity<?> getAllSubCategories() {
        List<SubCategorySimpleDTO> dtos= subCategoryService.getAllSubCategories();
        return new ResponseEntity<>(dtos,HttpStatus.OK);
    }
}
