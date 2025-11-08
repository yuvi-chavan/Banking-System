package com.example.customer_service.mapper;

import com.example.customer_service.dto.CustomerRequest;
import com.example.customer_service.dto.CustomerResponse;
import com.example.customer_service.model.Customer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CustomerMapper {

    /** Map CustomerRequest → Customer entity */
    public Customer toEntity(CustomerRequest request) {
        if (request == null) return null;

        Customer customer = new Customer();
        customer.setAadharNumber(request.getAadharNumber());
        customer.setPanNumber(request.getPanNumber());
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());

        return customer;
    }

    /** Map Customer entity → CustomerResponse */
    public CustomerResponse toResponse(Customer customer) {
        if (customer == null) return null;

        return CustomerResponse.builder()
                .id(customer.getId())
                .aadharNumber(customer.getAadharNumber())
                .panNumber(customer.getPanNumber())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .build();
    }

    /** Update existing Customer entity from CustomerRequest (ignore nulls) */
    public void updateEntityFromRequest(CustomerRequest request, Customer customer) {
        if (request == null || customer == null) return;

        if (request.getAadharNumber() != null) customer.setAadharNumber(request.getAadharNumber());
        if (request.getPanNumber() != null) customer.setPanNumber(request.getPanNumber());
        if (request.getFirstName() != null) customer.setFirstName(request.getFirstName());
        if (request.getLastName() != null) customer.setLastName(request.getLastName());
        if (request.getEmail() != null) customer.setEmail(request.getEmail());
        if (request.getPhone() != null) customer.setPhone(request.getPhone());
        if (request.getAddress() != null) customer.setAddress(request.getAddress());
    }

    /** Map List<Customer> → List<CustomerResponse> */
    public List<CustomerResponse> toResponseList(List<Customer> customers) {
        if (customers == null) return null;
        return customers.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}




