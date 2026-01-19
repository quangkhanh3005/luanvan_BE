package com.example.luanvan.dto.response;

import com.example.luanvan.enums.VoucherType;

import java.time.LocalDate;

public class VoucherDTOResponse {
    private int id;
    private String code;
    private LocalDate startDate;
    private LocalDate endDate;
    private int value;

    public VoucherDTOResponse() {
    }

    public VoucherDTOResponse(int id, String code, LocalDate startDate, LocalDate endDate, int value) {
        this.id = id;
        this.code = code;
        this.startDate = startDate;
        this.endDate = endDate;
        this.value = value;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

}
