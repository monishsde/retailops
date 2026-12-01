package com.retailops.customer.controller;


import tools.jackson.databind.ObjectMapper;
import com.retailops.customer.dto.CreateCustomerRequest;
import com.retailops.customer.dto.CustomerResponse;
import com.retailops.customer.exception.CustomerNotFoundException;
import com.retailops.customer.exception.DuplicateEmailException;
import com.retailops.customer.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomerService customerService;

    @Test
    void createCustomerSuccessfully() throws Exception {

        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("John");
        request.setEmail("john@gmail.com");
        request.setPhone("9876543210");

        CustomerResponse response = new CustomerResponse(
                1L, "John", "john@gmail.com", "9876543210"
        );

        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@gmail.com"));
    }

    @Test
    void getCustomerByIdSuccessfully() throws Exception {

        CustomerResponse response = new CustomerResponse(
                1L, "John", "john@gmail.com", "9876543210"
        );

        when(customerService.getCustomerById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"));
    }

    @Test
    void getAllCustomersSuccessfully() throws Exception {

        CustomerResponse response = new CustomerResponse(
                1L, "John", "john@gmail.com", "9876543210"
        );

        when(customerService.getAllCustomers())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/v1/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("John"))
                .andExpect(jsonPath("$[0].email").value("john@gmail.com"));
    }

    @Test
    void updateCustomerSuccessfully() throws Exception {

        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("John Smith");
        request.setEmail("johnsmith@gmail.com");
        request.setPhone("9876543210");

        CustomerResponse response = new CustomerResponse(
                1L, "John Smith", "johnsmith@gmail.com", "9876543210"
        );

        when(customerService.updateCustomer(
                eq(1L), any(CreateCustomerRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/v1/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Smith"))
                .andExpect(jsonPath("$.email").value("johnsmith@gmail.com"));
    }

    @Test
    void deleteCustomerSuccessfully() throws Exception {

        mockMvc.perform(delete("/api/v1/customers/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getCustomerNotFound() throws Exception {

        when(customerService.getCustomerById(999L))
                .thenThrow(new CustomerNotFoundException(
                        "Customer not found with id: 999"
                ));

        mockMvc.perform(get("/api/v1/customers/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Customer not found with id: 999"));
    }

    @Test
    void createCustomerWithDuplicateEmail() throws Exception {

        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("Alex");
        request.setEmail("john@gmail.com");
        request.setPhone("9876543211");

        when(customerService.createCustomer(any(CreateCustomerRequest.class)))
                .thenThrow(new DuplicateEmailException(
                        "Customer already exists with email: john@gmail.com"
                ));

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createCustomerWithInvalidData() throws Exception {

        CreateCustomerRequest request = new CreateCustomerRequest();
        request.setName("");
        request.setEmail("invalid-email");
        request.setPhone("9876543210");

        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
