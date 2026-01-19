package com.example.luanvan.service;

import com.example.luanvan.dto.request.CreateProductRequestDTO;
import com.example.luanvan.dto.request.CreateProductVariantRequestDTO;
import com.example.luanvan.dto.response.*;
import com.example.luanvan.entity.*;
import com.example.luanvan.mapper.ProductMapper;
import com.example.luanvan.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final SubCategoryRepository subCategoryRepository;
    private final SizeRepository sizeRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductMapper productMapper;
    private final ProductImageService productImageService;
    private final OrderDetailRepository orderDetailRepository;
    private final CartItemRepository cartItemRepository;

    public ProductService(ProductRepository productRepository, ProductVariantRepository productVariantRepository, SubCategoryRepository subCategoryRepository, SizeRepository sizeRepository, ProductImageRepository productImageRepository, ProductMapper productMapper, ProductImageService productImageService, OrderDetailRepository orderDetailRepository, CartItemRepository cartItemRepository) {
        this.productRepository = productRepository;
        this.productVariantRepository = productVariantRepository;
        this.subCategoryRepository = subCategoryRepository;
        this.sizeRepository = sizeRepository;
        this.productImageRepository = productImageRepository;
        this.productMapper = productMapper;
        this.productImageService = productImageService;
        this.orderDetailRepository = orderDetailRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public CreateProductResponseDTO createProduct(CreateProductRequestDTO createProductRequestDTO, List<MultipartFile> images) {
        String nameProduct = createProductRequestDTO.getName().trim();
        if (images.isEmpty()) {
            throw new IllegalArgumentException("Phải có ít nhất 1 ảnh");
        }
        if (nameProduct.isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        if (createProductRequestDTO.getSubCategoryId() == null) {
            throw new IllegalArgumentException("Loại sản phẩm không được để trống");
        }
        if (createProductRequestDTO.getVariants() == null||createProductRequestDTO.getVariants().isEmpty()) {
            throw new IllegalArgumentException("Phải nhập ít nhất là 1 kích thước");
        }
        if (createProductRequestDTO.getPrice() == null) {
            throw new IllegalArgumentException("Không được để giá tiền trống");
        }
        if (createProductRequestDTO.getPrice() < 1) {
            throw new IllegalArgumentException("Giá tiền phải lớn hơn 0");
        }
        SubCategory subCategory = subCategoryRepository.findById(createProductRequestDTO.getSubCategoryId())
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy loại sản phẩm "));
        if (productRepository.existsByNameIgnoreCase(createProductRequestDTO.getName())) {
            throw new IllegalArgumentException("Tên sản phẩm đã tồn tại.");
        }
        Product product = productMapper.toEntity(createProductRequestDTO);
        product.setSubCategory(subCategory);
        product.setActive(true);
        product.setCreatedAt(LocalDateTime.now());
        product = productRepository.save(product);

        List<String> imageNames = productImageService.uploadImageList(images);
        List<ProductImage> productImages = new ArrayList<>();
        for (String image : imageNames) {
            ProductImage productImage = new ProductImage();
            productImage.setProduct(product);
            productImage.setImageUrl(image);
            productImages.add(productImage);
        }
        productImageRepository.saveAll(productImages);
        for (CreateProductVariantRequestDTO variant : createProductRequestDTO.getVariants()) {
            if(variant.getQuantity()<1){
                throw new IllegalArgumentException("Số lượng sản phẩm không được dưới 1");
            }
            Size size = sizeRepository.findById(variant.getSizeId()).orElseThrow(() -> new NoSuchElementException("Không tồn tại kích thước này"));
            boolean checkExistSize = productVariantRepository.existsByProductIdAndSizeId(product.getId(), size.getId());
            if (checkExistSize) {
                throw new IllegalArgumentException("Kích thước này đã có ở sản phẩm này");
            }
            ProductVariant productVariant = new ProductVariant();
            productVariant.setProduct(product);
            productVariant.setQuantity(variant.getQuantity());
            productVariant.setSize(size);
            productVariantRepository.save(productVariant);
        }
        return productMapper.toCreateProductResponseDTO(product);
    }

    @Transactional
    public CreateProductResponseDTO updateProduct(Integer productId,Integer subCategoryId,Integer price,String name,String description , List<MultipartFile> images) throws IllegalArgumentException {
        Product product = getProductById(productId);
        String newName = name.trim();
        if (newName.isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống");
        }
        if(!name.equals(product.getName())){
            if(productRepository.existsByNameIgnoreCase(newName)){
                throw new IllegalArgumentException("Tên sản phẩm đã tồn tại");
            }
        }

        if (product.getSubCategory().getId()!=(subCategoryId)) {
            SubCategory subCategory = subCategoryRepository.findById(subCategoryId)
                    .orElseThrow(() -> new NoSuchElementException("Không tìm thấy loại sản phẩm"));
            product.setSubCategory(subCategory);
        }

        if(price==null){
            throw new IllegalArgumentException("Không được để giá tiền trống");
        }
        if ( price < 1) {
            throw new IllegalArgumentException("Giá tiền phải lớn hơn 0");
        }
        product.setName(newName);
        product.setDescription(description);
        product.setPrice(price);
        if (images != null && !images.isEmpty()) {
            List<ProductImage> oldProductImages=product.getImages();
            for (ProductImage productImage : oldProductImages) {
                productImageService.deleteFile(productImage.getImageUrl());
            }
            productImageRepository.deleteAllByProductId(productId);
            List<String> newImageNames = productImageService.uploadImageList(images);
            List<ProductImage> productImages = new ArrayList<>();
            for (String imageName : newImageNames) {
                ProductImage pImg = new ProductImage();
                pImg.setProduct(product);
                pImg.setImageUrl(imageName);
                productImages.add(pImg);
            }
            productImageRepository.saveAll(productImages);
        }

        Product updatedProduct = productRepository.save(product);
        return productMapper.toCreateProductResponseDTO(updatedProduct);
    }

    public void enableProduct(int productId) {
        Product product = getProductById(productId);
        if (!product.isActive()) {
            product.setActive(true);
            productRepository.save(product);
        }
    }

    public void disableProduct(int productId) {
        Product product = getProductById(productId);
        if (product.isActive()) {
            product.setActive(false);
            productRepository.save(product);
        }
    }
    @Transactional
    public void deleteProduct(int productId) {
        Product product = getProductById(productId);
        boolean checkExistOrder=orderDetailRepository.existsByVariant_Product_Id(product.getId());
        if(checkExistOrder){
            throw new IllegalArgumentException("Sản phẩm đang có trong đơn hàng nên không thể xóa");
        }
        cartItemRepository.deleteAllByProductVariant_Product_Id(product.getId());
        productImageRepository.deleteAllByProductId(product.getId());
        productVariantRepository.deleteAllByProductId(product.getId());
        productRepository.delete(product);
    }

    public List<AdminProductListResponseDTO> getAllProductsAdmin(String keyWord) {
        List<Product> products = productRepository.findAllByKeyword(keyWord);
        List<AdminProductListResponseDTO> DTOs = new ArrayList<>();
        for (Product product : products) {
            AdminProductListResponseDTO dto = productMapper.toAdminProductListResponseDTO(product);
            ProductImage image=product.getImages().get(0);
            dto.setImage(image.getImageUrl());
            int stock = 0;
            int variantCount = 0;
            for (ProductVariant productVariant : product.getVariants()) {
                variantCount++;
                stock += productVariant.getQuantity();
            }
            dto.setStock(stock);
            dto.setVariantCount(variantCount);
            SubCategory subCategory = product.getSubCategory();
            Category category = subCategory.getCategory();
            SubCategorySimpleDTO subCategorySimpleDTO = new SubCategorySimpleDTO();
            subCategorySimpleDTO.setName(subCategory.getName());
            subCategorySimpleDTO.setId(subCategory.getId());
            CategoryResponseDTO categoryResponseDTO = new CategoryResponseDTO();
            categoryResponseDTO.setName(category.getName());
            categoryResponseDTO.setId(category.getId());
            dto.setCategory(categoryResponseDTO);
            dto.setSubCategory(subCategorySimpleDTO);
            DTOs.add(dto);
        }
        return DTOs;
    }
    public AdminProductDetailResponseDTO getProductDetailAdmin(int productId) {
        Product product = getProductById(productId);
        AdminProductDetailResponseDTO dto = productMapper.toAdminProductDetailResponseDTO(product);
        List<String> imageNames=new ArrayList<>();
        for (ProductImage productImage : product.getImages()) {
            imageNames.add(productImage.getImageUrl());
        }
        dto.setImages(imageNames);
        Category category =product.getSubCategory().getCategory();
        CategoryResponseDTO categoryResponseDTO = new CategoryResponseDTO();
        categoryResponseDTO.setName(category.getName());
        categoryResponseDTO.setId(category.getId());
        dto.setCategory(categoryResponseDTO);
        List<ProductVariant> productVariants=product.getVariants();
        List<AdminProductVariantResponseDTO> adminProductVariantResponseDTOS=new ArrayList<>();
        for (ProductVariant productVariant1 : productVariants) {
            AdminProductVariantResponseDTO variantResponseDTO=new AdminProductVariantResponseDTO();
            variantResponseDTO.setId(productVariant1.getId());
            variantResponseDTO.setQuantity(productVariant1.getQuantity());
            SizeResponseDTO sizeResponseDTO=new SizeResponseDTO();
            sizeResponseDTO.setId(productVariant1.getSize().getId());
            sizeResponseDTO.setName(productVariant1.getSize().getName());
            variantResponseDTO.setSize(sizeResponseDTO);
            adminProductVariantResponseDTOS.add(variantResponseDTO);
        }
        dto.setVariants(adminProductVariantResponseDTOS);
        return dto;
    }
    public AdminUpdateProductResponseDTO getProductUpdateAdmin(int productId) {
        Product product = getProductById(productId);
        AdminUpdateProductResponseDTO dto = new AdminUpdateProductResponseDTO();
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setSubCategoryId(product.getSubCategory().getId());
        dto.setCategoryId(product.getSubCategory().getCategory().getId());
        dto.setDescription(product.getDescription());
        return dto;
    }

    public Product getProductById(int id) {
        return productRepository.findById(id).orElseThrow(()->new NoSuchElementException("Không tìm thấy sản phẩm"));
    }

    public ProductDetailDTO getProductDetail(int productId) {
        Product product=getProductById(productId);
        ProductDetailDTO dto=new ProductDetailDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        List<ProductImage> images=product.getImages();
        List<String> imageNames=new ArrayList<>();
        for (ProductImage productImage : images) {
            imageNames.add(productImage.getImageUrl());
        }
        dto.setImages(imageNames);
        dto.setPrice(product.getPrice());
        SubCategory subCategory =product.getSubCategory();
        Category category = subCategory.getCategory();
        SubCategorySimpleDTO categoryDTO=new SubCategorySimpleDTO(subCategory.getId(), subCategory.getName());
        CategoryResponseDTO categoryResponseDTO =new CategoryResponseDTO(category.getId(), category.getName());
        dto.setSubCategory(categoryDTO);
        dto.setCategory(categoryResponseDTO);
        dto.setActive(product.isActive());
        List<VariantItemResponse> variantItemResponses=new ArrayList<>();
        List<ProductVariant> productVariants=productVariantRepository.findByProductIdOrderBySizeIdAsc(productId);
        for (ProductVariant productVariant : productVariants) {
            VariantItemResponse variantItemResponse=new VariantItemResponse();
            variantItemResponse.setId(productVariant.getId());
            variantItemResponse.setSizeName(productVariant.getSize().getName());
            variantItemResponse.setMaxQuantity(productVariant.getQuantity());
            variantItemResponses.add(variantItemResponse);
        }
        dto.setVariants(variantItemResponses);
        return dto;
    }
    public List<ProductResponseDTO> getProductsBySearch(String keyword) {
        List<Product> products=productRepository.searchProduct(keyword);
        List<ProductResponseDTO> dtos=new ArrayList<>();
        for (Product product : products) {
            ProductResponseDTO dto=productMapper.toProductResponseDTO(product);
            ProductImage image=product.getImages().get(0);
            dto.setImage(image.getImageUrl());
            dtos.add(dto);
        }
        return dtos;
    }
    public List<ProductResponseDTO> getProductsBySearchModal(String keyword) {
        Pageable pageable= PageRequest.of(0, 4);
        List<Product> products=productRepository.searchProductModal(keyword, pageable);
        List<ProductResponseDTO> dtos=new ArrayList<>();
        for (Product product : products) {
            ProductResponseDTO dto=productMapper.toProductResponseDTO(product);
            ProductImage image=product.getImages().get(0);
            dto.setImage(image.getImageUrl());
            dtos.add(dto);
        }
        return dtos;
    }
}
