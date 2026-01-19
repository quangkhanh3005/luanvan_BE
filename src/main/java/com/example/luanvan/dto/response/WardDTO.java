package com.example.luanvan.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WardDTO {
    @JsonProperty("WardCode")
    private String wardCode;
    @JsonProperty("WardName")
    private String wardName;

    public WardDTO(String wardCode, String wardName) {
        this.wardCode = wardCode;
        this.wardName = wardName;
    }

    public WardDTO() {
    }

    public String getWardCode() {
        return wardCode;
    }

    public void setWardCode(String wardCode) {
        this.wardCode = wardCode;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }
}
