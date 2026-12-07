package com.example.brainy_bee_kids_backend.dto;

public class KidResponse {

    private Long kidId;
    private String fullName;

    public KidResponse() {
    }

    public KidResponse(Long kidId, String fullName) {
        this.kidId = kidId;
        this.fullName = fullName;
    }

    public Long getKidId() {
        return kidId;
    }

    public String getFullName() {
        return fullName;
    }
}
