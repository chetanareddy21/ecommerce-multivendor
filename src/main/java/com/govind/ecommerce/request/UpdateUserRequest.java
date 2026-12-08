package com.govind.ecommerce.request;

import lombok.Data;

@Data
public class UpdateUserRequest {
    private String fullName;
    private String mobile;
}