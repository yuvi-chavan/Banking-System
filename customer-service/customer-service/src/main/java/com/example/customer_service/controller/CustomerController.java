package com.example.customer_service.controller;

import com.example.customer_service.dto.CustomerRequest;
import com.example.customer_service.dto.CustomerResponse;
import com.example.customer_service.service.CustomerService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /** ✅ Register a new customer */
    @PostMapping
    public ResponseEntity<CustomerResponse> register(@Valid @RequestBody CustomerRequest request) {
        logger.info("Request to register customer: {}", request);
        CustomerResponse createdCustomer = customerService.register(request);
        logger.debug("Created CustomerResponse: {}", createdCustomer);
        return ResponseEntity.status(201).body(createdCustomer);
    }

    /** ✅ Fetch by ID */
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getById(@PathVariable Long id) {
        logger.info("Fetching customer with ID: {}", id);
        CustomerResponse customer = customerService.getById(id);
        logger.debug("Fetched CustomerResponse: {}", customer);
        return ResponseEntity.ok(customer);
    }

    /** ✅ Check if customer exists */
    @GetMapping("/exist/{id}")
    public ResponseEntity<Boolean> existsById(@PathVariable Long id) {
        logger.info("Checking if customer exists with ID: {}", id);
        Boolean exists = customerService.existsById(id);
        logger.debug("Existence check result: {}", exists);
        return ResponseEntity.ok(exists);
    }

    /** ✅ Fetch all customers */
    @GetMapping
    public ResponseEntity<List<CustomerResponse>> listAll() {
        logger.info("Fetching all customers");
        List<CustomerResponse> customers = customerService.listAll();
        logger.debug("Total customers retrieved: {}", customers.size());
        return ResponseEntity.ok(customers);
    }

    /** ✅ Update customer */
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        logger.info("Updating customer ID {}: {}", id, request);
        CustomerResponse updated = customerService.update(id, request);
        logger.debug("Updated CustomerResponse: {}", updated);
        return ResponseEntity.ok(updated);
    }

    /** ✅ Delete customer */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        logger.info("Deleting customer ID: {}", id);
        customerService.delete(id);
        logger.info("Customer deleted successfully, ID: {}", id);
        return ResponseEntity.noContent().build();
    }
}

