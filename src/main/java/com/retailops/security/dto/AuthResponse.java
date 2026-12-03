package com.retailops.security.dto;

import com.retailops.security.service.JwtService;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {

    private String token;
}
