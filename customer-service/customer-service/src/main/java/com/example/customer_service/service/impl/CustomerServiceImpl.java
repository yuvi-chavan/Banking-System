package com.example.customer_service.service.impl;

import com.example.customer_service.dto.CustomerRequest;
import com.example.customer_service.dto.CustomerResponse;
import com.example.customer_service.exception.BadRequestException;
import com.example.customer_service.exception.NotFoundException;
import com.example.customer_service.mapper.CustomerMapper;
import com.example.customer_service.model.Customer;
import com.example.customer_service.repository.CustomerRepository;
import com.example.customer_service.service.CustomerService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Override
    @Transactional
    public CustomerResponse register(CustomerRequest request) {
        log.info("Registering customer: {}", request);

        if (customerRepository.findByAadharNumber(request.getAadharNumber()).isPresent()) {
            log.warn("Aadhaar already exists: {}", request.getAadharNumber());
            throw new BadRequestException("Aadhaar already exists");
        }

        if (customerRepository.findByPanNumber(request.getPanNumber()).isPresent()) {
            log.warn("PAN already exists: {}", request.getPanNumber());
            throw new BadRequestException("PAN already exists");
        }

        Customer saved = customerRepository.save(customerMapper.toEntity(request));
        CustomerResponse response = customerMapper.toResponse(saved);

        log.info("Customer saved: {}", response);
        return response;
    }

    @Override
    @Cacheable(value = "customers", key = "#id")
    public CustomerResponse getById(Long id) {
        log.info("Fetching customer with ID: {}", id);

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + id));

        CustomerResponse response = customerMapper.toResponse(customer);
        log.debug("CustomerResponse fetched: {}", response);

        return response;
    }

    @Override
    @Cacheable(value = "customers", key = "'all'")
    public List<CustomerResponse> listAll() {
        log.info("Fetching all customers from DB");

        List<Customer> customers = customerRepository.findAll();
        log.info("Total customers fetched from DB: {}", customers.size());

        List<CustomerResponse> responses = customerMapper.toResponseList(customers);
        log.debug("Total CustomerResponse objects after mapping: {}", responses.size());

        return responses;
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        log.info("Updating customer with ID: {} and request: {}", id, request);

        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + id));

        if (!request.getAadharNumber().equals(existing.getAadharNumber()) &&
                customerRepository.findByAadharNumber(request.getAadharNumber()).isPresent()) {
            log.warn("Aadhaar already exists: {}", request.getAadharNumber());
            throw new BadRequestException("Aadhaar already exists");
        }

        if (!request.getPanNumber().equals(existing.getPanNumber()) &&
                customerRepository.findByPanNumber(request.getPanNumber()).isPresent()) {
            log.warn("PAN already exists: {}", request.getPanNumber());
            throw new BadRequestException("PAN already exists");
        }

        customerMapper.updateEntityFromRequest(request, existing);
        Customer updated = customerRepository.save(existing);

        CustomerResponse response = customerMapper.toResponse(updated);
        log.info("Customer updated successfully: {}", response);

        return response;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.info("Deleting customer with ID: {}", id);

        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found with ID: " + id));

        customerRepository.delete(existing);
        log.info("Customer deleted successfully, ID: {}", id);
    }

    @Override
    @Cacheable(value = "customersExists", key = "#id")
    public boolean existsById(Long id) {
        boolean exists = customerRepository.existsById(id);
        log.info("Checking existence for customer ID {}: {}", id, exists);
        return exists;
    }
}
