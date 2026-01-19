package com.example.luanvan.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DistrictDTO {
    @JsonProperty("DistrictID")
    private Integer districtId;
    @JsonProperty("DistrictName")
    private String districtName;

    public DistrictDTO(Integer districtId, String districtName) {
        this.districtId = districtId;
        this.districtName = districtName;
    }

    public DistrictDTO() {
    }

    public Integer getDistrictId() {
        return districtId;
    }

    public void setDistrictId(Integer districtId) {
        this.districtId = districtId;
    }

    public String getDistrictName() {
        return districtName;
    }

    public void setDistrictName(String districtName) {
        this.districtName = districtName;
    }
}
