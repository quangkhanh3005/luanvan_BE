package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CreateProductRequestDTO;
import com.example.luanvan.dto.request.CreateProductVariantRequestDTO;
import com.example.luanvan.dto.response.*;
import com.example.luanvan.service.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class ProductController {
    private final ProductService productService;
    private final ObjectMapper objectMapper;
    public ProductController(ProductService productService, ObjectMapper objectMapper) {
        this.productService = productService;
        this.objectMapper = objectMapper;
    }

    @PostMapping(value = "/admin/products", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> createProduct(
            @RequestParam("name") String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("price") Integer price,
            @RequestParam("subCategoryId") Integer subCategoryId,
            @RequestParam("variants") String variants,
            @RequestPart(value = "images") List<MultipartFile> images
    ) {
        try {
            List<CreateProductVariantRequestDTO> productVariantRequestDTOS;
            try {
                productVariantRequestDTOS = objectMapper.readValue(variants, new TypeReference<List<CreateProductVariantRequestDTO>>() {
                });
            } catch (JsonProcessingException e) {
                return new ResponseEntity<>("Lỗi định dạng kích thước",HttpStatus.BAD_REQUEST);
            }
            CreateProductRequestDTO requestDTO = new CreateProductRequestDTO();
            requestDTO.setName(name);
            requestDTO.setDescription(description);
            requestDTO.setPrice(price);
            requestDTO.setSubCategoryId(subCategoryId);
            requestDTO.setVariants(productVariantRequestDTOS);
            CreateProductResponseDTO dto = productService.createProduct(requestDTO, images);
            ApiResponse<CreateProductResponseDTO> response = ApiResponse.success(dto, "Tạo sản phẩm thành công");
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }
        catch (NoSuchElementException see){
            ApiResponse<?> response=ApiResponse.error(see.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/admin/products")
    public ResponseEntity<?> getAllProducts(@RequestParam(required = false) String keyWord) {
        List<AdminProductListResponseDTO> dtoList=productService.getAllProductsAdmin(keyWord);
        ApiResponse<List<AdminProductListResponseDTO>> response=ApiResponse.success(dtoList,"Thành Công");
        return ResponseEntity.ok(response);
    }
    @GetMapping("/admin/products/{id}")
    public ResponseEntity<?> getAdminProductById(@PathVariable int id) {
        try {
            AdminProductDetailResponseDTO dto=productService.getProductDetailAdmin(id);
            ApiResponse<AdminProductDetailResponseDTO> response=ApiResponse.success(dto,"Thành công");
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        catch (NoSuchElementException see){
            ApiResponse<?> response=ApiResponse.error(see.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/admin/products/{id}/update")
    public ResponseEntity<?> getUpdateProductById(@PathVariable int id) {
        try {
            AdminUpdateProductResponseDTO dto=productService.getProductUpdateAdmin(id);
            ApiResponse<AdminUpdateProductResponseDTO> response=ApiResponse.success(dto,"Thành công");
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        catch (NoSuchElementException see){
            ApiResponse<?> response=ApiResponse.error(see.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @PutMapping(value = "/admin/products/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateProductById(@PathVariable int id,
                                               @RequestParam("name") String name,
                                               @RequestParam(value = "description", required = false) String description,
                                               @RequestParam("price") Integer price,
                                               @RequestParam("subCategoryId") Integer subCategoryId,
                                               @RequestPart(value = "images", required = false) List<MultipartFile> images){
        try {
            CreateProductResponseDTO dto = productService.updateProduct(id,subCategoryId,price,name,description, images);
            ApiResponse<CreateProductResponseDTO> response = ApiResponse.success(dto, "Tạo sản phẩm thành công");
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }catch (DataIntegrityViolationException dive){
            ApiResponse<?> response=ApiResponse.error(dive.getMessage());
            return new ResponseEntity<>(response,HttpStatus.CONFLICT);
        }
        catch (NoSuchElementException see){
            ApiResponse<?> response=ApiResponse.error(see.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @PutMapping("/admin/products/{id}/enable")
    public ResponseEntity<?> enableProduct(@PathVariable int id) {
        try {
            productService.enableProduct(id);
            ApiResponse<?>response= ApiResponse.success(null,"Kích hoạt sản phẩm thành công");
            return ResponseEntity.ok().body(response);
        }
        catch (NoSuchElementException see){
            ApiResponse<?> response=ApiResponse.error(see.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @PutMapping("/admin/products/{id}/disable")
    public ResponseEntity<?> disableProduct(@PathVariable int id) {
        try {
            productService.disableProduct(id);
            ApiResponse<?>response= ApiResponse.success(null,"Ngừng sản phẩm thành công");
            return ResponseEntity.ok().body(response);
        }
        catch (NoSuchElementException see){
            ApiResponse<?> response=ApiResponse.error(see.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }

    }

    @DeleteMapping("/admin/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable int id) {
        try {
            productService.deleteProduct(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        catch (NoSuchElementException see) {
            ApiResponse<?> response = ApiResponse.error(see.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }catch (IllegalArgumentException iae){
            ApiResponse<?> response=ApiResponse.error(iae.getMessage());
            return new ResponseEntity<>(response,HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/products/{id}")
    public ResponseEntity<?> getProductDetail(@PathVariable int id) {
        try {
            ProductDetailDTO dto=productService.getProductDetail(id);
            ApiResponse<ProductDetailDTO> response=ApiResponse.success(dto,"Thành công");
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        catch (NoSuchElementException see){
            ApiResponse<?> response=ApiResponse.error(see.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/products/detail/{id}")
    public ResponseEntity<?> getProductById(@PathVariable int id) {
        try {
            ProductDetailDTO dto=productService.getProductDetail(id);
            ApiResponse<ProductDetailDTO> response=ApiResponse.success(dto,"Thành Công");
            return ResponseEntity.ok(response);
        }
        catch (NoSuchElementException nsee){
            ApiResponse<?> response=ApiResponse.error(nsee.getMessage());
            return new ResponseEntity<>(response,HttpStatus.NOT_FOUND);
        }
    }
    @GetMapping("/products/search")
    public ResponseEntity<?> searchProducts(@RequestParam("keyword") String keyword) {
        List<ProductResponseDTO> data=productService.getProductsBySearch(keyword);
        return new ResponseEntity<>(data, HttpStatus.OK);
    }
    @GetMapping("/products/search-modal")
    public ResponseEntity<?> searchModalProducts(@RequestParam("keyword") String keyword) {
        List<ProductResponseDTO> data=productService.getProductsBySearchModal(keyword);
        return new ResponseEntity<>(data, HttpStatus.OK);
    }
}
