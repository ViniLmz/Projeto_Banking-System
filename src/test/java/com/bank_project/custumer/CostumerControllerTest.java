
package com.bank_project.custumer;

import com.bank_project.auth.JwtService;
import com.bank_project.user.CustomUserDetailsService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CostumerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private CustomerMapper customerMapper;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void shouldReturn200OKWhenFetchingCustomers() throws Exception {

        when(customerService.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnById200() throws Exception {

        Custumer customer = new Custumer();
        customer.setId(1L);
        customer.setName("Vinicius Lima");
        customer.setEmail("vinicius@email.com");
        customer.setCpf("12345678900");

        CustomerResponse response = new CustomerResponse(
                1L,
                "Vinicius Lima",
                "vinicius@email.com"
        );

        when(customerService.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Vinicius Lima"))
                .andExpect(jsonPath("$.email").value("vinicius@email.com"));
    }

    @Test
    void shouldReturn404WhenCustomerNotFound() throws Exception {

        when(customerService.findById(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn201WhenCreate() throws Exception {

        Custumer customer = new Custumer();
        customer.setId(1L);
        customer.setName("Vinicius Lima");
        customer.setEmail("vinicius@email.com");
        customer.setCpf("12345678900");

        CustomerRequest request = new CustomerRequest(
                "Vinicius Lima",
                "12345678900",
                "vinicius@email.com"
        );

        CustomerResponse response = new CustomerResponse(
                1L,
                "Vinicius Lima",
                "vinicius@email.com"
        );

        when(customerMapper.toEntity(any(CustomerRequest.class)))
                .thenReturn(customer);

        when(customerService.save(any(Custumer.class)))
                .thenReturn(customer);

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Vinicius Lima",
                                    "email": "vinicius@email.com",
                                    "cpf": "12345678900"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Vinicius Lima"))
                .andExpect(jsonPath("$.email").value("vinicius@email.com"));
    }

    @Test
    void shouldReturn200WhenUpdate() throws Exception {

        Custumer customer = new Custumer();
        customer.setId(1L);
        customer.setName("Vinicius Lima");
        customer.setEmail("vinicius@email.com");
        customer.setCpf("12345678900");

        CustomerResponse response = new CustomerResponse(
                1L,
                "Vinicius Lima",
                "vinicius@email.com"
        );

        when(customerMapper.toEntity(any(CustomerRequest.class)))
                .thenReturn(customer);

        when(customerService.update(eq(1L), any(Custumer.class)))
                .thenReturn(customer);

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Vinicius Lima",
                                    "email": "vinicius@email.com",
                                    "cpf": "12345678900"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Vinicius Lima"))
                .andExpect(jsonPath("$.email").value("vinicius@email.com"));
    }

    @Test
    void shouldDeleteByIdReturn204() throws Exception {

        mockMvc.perform(delete("/api/customers/1"))
                .andExpect(status().isNoContent());

        verify(customerService).delete(1L);
    }
}
