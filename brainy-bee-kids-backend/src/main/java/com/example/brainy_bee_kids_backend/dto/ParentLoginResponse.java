package com.example.brainy_bee_kids_backend.dto;

public class ParentLoginResponse {

    private Long parentId;
    private String fullName;
    private String email;
    private String message;

    public ParentLoginResponse() {
    }

    public ParentLoginResponse(
            Long parentId,
            String fullName,
            String email,
            String message) {

        this.parentId = parentId;
        this.fullName = fullName;
        this.email = email;
        this.message = message;
    }

    public Long getParentId() {
        return parentId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getMessage() {
        return message;
    }
}
