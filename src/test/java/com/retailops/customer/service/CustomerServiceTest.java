package com.retailops.customer.service;


import com.retailops.customer.dto.CreateCustomerRequest;
import com.retailops.customer.dto.CustomerResponse;
import com.retailops.customer.entity.Customer;
import com.retailops.customer.exception.CustomerNotFoundException;
import com.retailops.customer.exception.DuplicateEmailException;
import com.retailops.customer.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;
    private CreateCustomerRequest request;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setName("John");
        customer.setEmail("john@gmail.com");
        customer.setPhone("9876543210");

        request = new CreateCustomerRequest();
        request.setName("John");
        request.setEmail("john@gmail.com");
        request.setPassword("John@123");
        request.setPhone("9876543210");
    }

    @Test
    void createCustomerSuccessfully() {
        when(customerRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode("John@123"))
                .thenReturn("hashed-password");

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(customer);

        CustomerResponse response = customerService.createCustomer(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John", response.getName());
        assertEquals("john@gmail.com", response.getEmail());

        ArgumentCaptor<Customer> captor =
                ArgumentCaptor.forClass(Customer.class);

        verify(customerRepository).save(captor.capture());

        assertEquals("hashed-password", captor.getValue().getPassword());
        verify(passwordEncoder).encode("John@123");
    }



    @Test
    void createCustomerWithDuplicateEmailThrowsException() {
        when(customerRepository.existsByEmail(request.getEmail()))
                .thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> customerService.createCustomer(request));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getCustomerByIdSuccessfully() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        CustomerResponse response = customerService.getCustomerById(1L);

        assertEquals(1L, response.getId());
        assertEquals("John", response.getName());
        assertEquals("john@gmail.com", response.getEmail());
    }

    @Test
    void getCustomerByIdWhenCustomerDoesNotExistThrowsException() {
        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> customerService.getCustomerById(999L));
    }

    @Test
    void getAllCustomersSuccessfully() {
        when(customerRepository.findAll())
                .thenReturn(List.of(customer));

        List<CustomerResponse> responses = customerService.getAllCustomers();

        assertEquals(1, responses.size());
        assertEquals("John", responses.get(0).getName());
        assertEquals("john@gmail.com", responses.get(0).getEmail());
    }

    @Test
    void updateCustomerSuccessfully() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.existsByEmail(request.getEmail()))
                .thenReturn(false);

        when(customerRepository.save(any(Customer.class)))
                .thenReturn(customer);

        CustomerResponse response = customerService.updateCustomer(1L, request);

        assertEquals(1L, response.getId());
        assertEquals("John", response.getName());
        assertEquals("john@gmail.com", response.getEmail());

        verify(customerRepository).save(customer);
    }

    @Test
    void updateCustomerWithDuplicateEmailThrowsException() {
        CreateCustomerRequest updateRequest = new CreateCustomerRequest();
        updateRequest.setName("Alex");
        updateRequest.setEmail("alex@gmail.com");
        updateRequest.setPhone("9876543211");

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository.existsByEmail("alex@gmail.com"))
                .thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> customerService.updateCustomer(1L, updateRequest));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void deleteCustomerSuccessfully() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        customerService.deleteCustomer(1L);

        verify(customerRepository).delete(customer);
    }

    @Test
    void deleteCustomerWhenCustomerDoesNotExistThrowsException() {
        when(customerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> customerService.deleteCustomer(999L));

        verify(customerRepository, never()).delete(any(Customer.class));
    }


}

