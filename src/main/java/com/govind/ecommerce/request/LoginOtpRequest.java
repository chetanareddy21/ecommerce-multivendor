package com.govind.ecommerce.request;

import com.govind.ecommerce.domain.USER_ROLE;
import lombok.Data;

@Data
public class LoginOtpRequest {
    private String email;
    private String otp;
    USER_ROLE role;


}
