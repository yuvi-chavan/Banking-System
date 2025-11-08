package com.example.customer_service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerResponse {

    private Long id;
    private String aadharNumber;
    private String panNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
}

