package com.example.luanvan.dto.response;

public class TopUserDTO {
    private int id;
    private String fullName;
    private String email;
    private Long totalOrder;

    public TopUserDTO() {
    }

    public TopUserDTO(int id, String fullName, String email, Long totalOrder) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.totalOrder = totalOrder;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getTotalOrder() {
        return totalOrder;
    }

    public void setTotalOrder(Long totalOrder) {
        this.totalOrder = totalOrder;
    }
}
