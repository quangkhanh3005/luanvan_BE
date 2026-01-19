package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CreateVariantRequest;
import com.example.luanvan.dto.request.UpdateProductVariantRequestDTO;
import com.example.luanvan.dto.response.AdminProductVariantResponseDTO;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.service.ProductVariantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class ProductVariantController {
    private final ProductVariantService productVariantService;

    public ProductVariantController(ProductVariantService productVariantService) {
        this.productVariantService = productVariantService;
    }

    @PostMapping("/admin/variants")
    public ResponseEntity<?> createProductVariant(@RequestBody CreateVariantRequest requestDTO) {
        try {
            AdminProductVariantResponseDTO data=productVariantService.create(requestDTO);
            ApiResponse<AdminProductVariantResponseDTO> response=ApiResponse.success(data,"Thêm biến thể thành công");
            return new ResponseEntity<>(response,HttpStatus.OK);
        }catch (IllegalArgumentException iae) {
            ApiResponse<?> response = ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @PutMapping("/admin/variants/{id}")
    public ResponseEntity<?> updateProductVariant(@RequestBody UpdateProductVariantRequestDTO requestDTO, @PathVariable int id) {
        try {
            AdminProductVariantResponseDTO data=productVariantService.update(id, requestDTO);
            ApiResponse<AdminProductVariantResponseDTO> response=ApiResponse.success(data,"Thêm biến thể thành công");
            return new ResponseEntity<>(response,HttpStatus.OK);
        }catch (IllegalArgumentException iae) {
            ApiResponse<?> response = ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @DeleteMapping("/admin/variants/{id}")
    public ResponseEntity<?> deleteProductVariant(@PathVariable int id) {
        try {
            productVariantService.deleteVariant(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }catch (IllegalArgumentException iae) {
            ApiResponse<?> response = ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
}
