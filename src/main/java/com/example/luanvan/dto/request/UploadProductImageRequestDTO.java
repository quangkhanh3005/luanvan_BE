package com.example.luanvan.dto.request;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class UploadProductImageRequestDTO {
    private MultipartFile primaryImage;
    private List<MultipartFile> images;
    private int productId;

    public UploadProductImageRequestDTO() {
    }



    public MultipartFile getPrimaryImage() {
        return primaryImage;
    }

    public void setPrimaryImage(MultipartFile primaryImage) {
        this.primaryImage = primaryImage;
    }

    public List<MultipartFile> getImages() {
        return images;
    }

    public void setImages(List<MultipartFile> images) {
        this.images = images;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }
}
