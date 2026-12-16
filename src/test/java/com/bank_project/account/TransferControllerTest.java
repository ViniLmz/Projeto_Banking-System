package com.bank_project.account;

import com.bank_project.account.domain.Account;
import com.bank_project.auth.JwtService;
import com.bank_project.exception.IdempotencyKeyConflictException;
import com.bank_project.transfer.*;
import com.bank_project.user.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransferController.class)
public class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferService transferService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private TransferMapper mapper;
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void shouldReturn409WhenIdempotencyKeyIsUsedWithDifferentData() throws Exception {

        when(transferService.transfer(
                anyString(),
                any(TransferRequest.class)
        )).thenThrow(
                new IdempotencyKeyConflictException(
                        "Idempotency key already used with different transfer data"
                )
        );

        mockMvc.perform(post("/api/transfers")
                        .header("Idempotency-Key", "transfer-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                    {
                        "sourceAccountId": 1,
                        "targetAccountId": 2,
                        "amount": 5000.00
                    }
                    """))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn200WhenTransfer() throws Exception {

        Account source = new Account();
        source.setId(1L);

        Account target = new Account();
        target.setId(2L);

        Transfer transfer = new Transfer(
                1L,
                source,
                target,
                new BigDecimal("2000.00"),
                LocalDateTime.of(2026, 11, 2, 15, 0),
                "COMPLETED",
                "transfer-123"
        );

        TransferResponse response = new TransferResponse(
                1L,
                1L,
                2L,
                new BigDecimal("2000.00"),
                LocalDateTime.of(2026, 11, 2, 15, 0),
                "COMPLETED"
        );

        when(transferService.transfer(
                anyString(),
                any(TransferRequest.class)
        )).thenReturn(transfer);

        when(mapper.toResponse(transfer)).thenReturn(response);

        mockMvc.perform(post("/api/transfers")
                        .header("Idempotency-Key", "transfer-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "sourceAccountId": 1,
                                "targetAccountId": 2,
                                "amount": 2000.00
                            }
                            """))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sourceAccountId").value(1))
                .andExpect(jsonPath("$.targetAccountId").value(2))
                .andExpect(jsonPath("$.amount").value(2000.00))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(transferService).transfer(
                anyString(),
                any(TransferRequest.class)
        );

        verify(mapper).toResponse(transfer);
    }

    @Test
    void shouldReturn200WhenFindAll() throws Exception {

        when(transferService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}