package com.example.luanvan.dto.response;

import com.example.luanvan.entity.Product;

public class ProductSeller {
    private Product product;
    private Long totalSold;
    public ProductSeller() {}
    public ProductSeller(Product product, Long totalSold) {
        this.product = product;
        this.totalSold = totalSold;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Long getTotalSold() {
        return totalSold;
    }

    public void setTotalSold(Long totalSold) {
        this.totalSold = totalSold;
    }
}
