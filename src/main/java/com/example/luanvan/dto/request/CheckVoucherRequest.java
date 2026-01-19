package com.example.luanvan.dto.request;

public class CheckVoucherRequest {
    private String code;

    public CheckVoucherRequest() {
    }
    public CheckVoucherRequest(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
}
