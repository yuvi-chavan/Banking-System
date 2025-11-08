package com.example.customer_service.service;

import com.example.customer_service.dto.CustomerRequest;
import com.example.customer_service.dto.CustomerResponse;

import java.util.List;

public interface CustomerService {

    // Register a new customer
    CustomerResponse register(CustomerRequest customerRequest);

    // Get customer by ID
    CustomerResponse getById(Long id);

    // List all customers
    List<CustomerResponse> listAll();

    // Update existing customer
    CustomerResponse update(Long id, CustomerRequest customerRequest);

    // Delete a customer by ID
    void delete(Long id);

    // Check if a customer exists
    boolean existsById(Long id);
}

