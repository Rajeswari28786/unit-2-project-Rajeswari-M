
package com.example.brainy_bee_kids_backend.dto;

public class ParentRegistrationResponse {

    private Long parentId;
    private String fullName;
    private String email;
    private String kidName;
    private String message;

    public ParentRegistrationResponse() {
    }

    public ParentRegistrationResponse(
            Long parentId,
            String fullName,
            String email,
            String kidName,
            String message) {

        this.parentId = parentId;
        this.fullName = fullName;
        this.email = email;
        this.kidName = kidName;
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

    public String getKidName() {
        return kidName;
    }

    public String getMessage() {
        return message;
    }
}

