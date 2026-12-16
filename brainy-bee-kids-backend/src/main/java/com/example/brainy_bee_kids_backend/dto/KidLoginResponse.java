package com.example.brainy_bee_kids_backend.dto;

public class KidLoginResponse {

    private Long kidId;
    private String fullName;
    private String token;

    public KidLoginResponse(
            Long kidId,
            String fullName,
            String token) {
        this.kidId = kidId;
        this.fullName = fullName;
        this.token = token;
    }

    public Long getKidId() {
        return kidId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getToken() {
        return token;
    }
}
