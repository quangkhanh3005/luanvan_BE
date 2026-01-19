package com.example.luanvan.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ProvinceDTO {
    @JsonProperty("ProvinceID")
    private Integer provinceID;
    @JsonProperty("ProvinceName")
    private String provinceName;

    public ProvinceDTO() {
    }

    public Integer getProvinceID() {
        return provinceID;
    }

    public void setProvinceID(Integer provinceID) {
        this.provinceID = provinceID;
    }

    public String getProvinceName() {
        return provinceName;
    }

    public void setProvinceName(String provinceName) {
        this.provinceName = provinceName;
    }
}
