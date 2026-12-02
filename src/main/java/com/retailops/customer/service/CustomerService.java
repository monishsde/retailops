package com.retailops.customer.service;

import com.retailops.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.retailops.customer.dto.CreateCustomerRequest;
import com.retailops.customer.dto.CustomerResponse;
import com.retailops.customer.entity.Customer;
import com.retailops.customer.exception.DuplicateEmailException;

import com.retailops.customer.exception.CustomerNotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    private final PasswordEncoder passwordEncoder;

    public CustomerResponse createCustomer(CreateCustomerRequest request) {

        // Check whether email already exists
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(
                    "Customer already exists with email: " + request.getEmail()
            );
        }

        // Create customer entity
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customer.setPhone(request.getPhone());

        // Save customer in database
        Customer savedCustomer = customerRepository.save(customer);

        // Convert entity into response DTO
        return new CustomerResponse(
                savedCustomer.getId(),
                savedCustomer.getName(),
                savedCustomer.getEmail(),
                savedCustomer.getPhone()
        );
    }

    public CustomerResponse getCustomerById(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with id: " + id
                ));

        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone()
        );
    }

    public List<CustomerResponse> getAllCustomers() {

        return customerRepository.findAll()
                .stream()
                .map(customer -> new CustomerResponse(
                        customer.getId(),
                        customer.getName(),
                        customer.getEmail(),
                        customer.getPhone()
                ))
                .toList();
    }

    public CustomerResponse updateCustomer(Long id, CreateCustomerRequest request) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with id: " + id
                ));

        if (customerRepository.existsByEmail(request.getEmail())
                && !customer.getEmail().equals(request.getEmail())) {

            throw new DuplicateEmailException(
                    "Customer already exists with email: " + request.getEmail()
            );
        }

        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());

        Customer updatedCustomer = customerRepository.save(customer);

        return new CustomerResponse(
                updatedCustomer.getId(),
                updatedCustomer.getName(),
                updatedCustomer.getEmail(),
                updatedCustomer.getPhone()
        );
    }

    public void deleteCustomer(Long id) {

        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(
                        "Customer not found with id: " + id
                ));

        customerRepository.delete(customer);
    }

}