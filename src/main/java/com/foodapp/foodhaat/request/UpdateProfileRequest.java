package com.foodapp.foodhaat.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String fullName;
    private String status;
}
