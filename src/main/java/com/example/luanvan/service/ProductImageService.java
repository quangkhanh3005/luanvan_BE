package com.example.luanvan.service;

import com.example.luanvan.dto.request.UploadProductImageRequestDTO;
import com.example.luanvan.entity.Product;
import com.example.luanvan.entity.ProductImage;
import com.example.luanvan.repository.ProductImageRepository;
import com.example.luanvan.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
@Service
public class ProductImageService {
    private final Path UPLOAD_DIR = Paths.get(System.getProperty("user.dir"), "uploads");
    private final ProductImageRepository productImageRepository;
    private final ProductRepository productRepository;

    public ProductImageService(ProductImageRepository productImageRepository, ProductRepository productRepository) {
        this.productImageRepository = productImageRepository;
        this.productRepository = productRepository;
    }

    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(UPLOAD_DIR);
        } catch (IOException e) {
            throw new RuntimeException("Không thể tạo thư mục uploads", e);
        }
    }

    public void deleteFile(String fileName){
        try{
            Path filePath = UPLOAD_DIR.resolve(fileName);
            Files.deleteIfExists(filePath);
        }
        catch (IOException e){
            e.printStackTrace();
        }
    }
    public String uploadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
//        if (!isValidImageFile(file)) {
//            throw new IllegalArgumentException("Định dạng file không hợp lệ: " + file.getOriginalFilename());
//        }
        try {
            String fileName = "post_" + UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = UPLOAD_DIR.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Upload thất bại: " + file.getOriginalFilename(), e);
        }
    }
    public List<String> uploadImageList(List<MultipartFile> fileList) {
        List <String> listImageName = new ArrayList<>();
        if (fileList == null || fileList.isEmpty()) {
            return listImageName;
        }
        for (MultipartFile file : fileList) {
            if (!file.isEmpty()) {
                String fileName = uploadImage(file);
                listImageName.add(fileName);
            }
        }
        return listImageName;
    }
    private boolean isValidImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && (
                contentType.equals("image/jpeg") || contentType.equals("image/png") || contentType.equals("image/gif")
        );
    }
}
