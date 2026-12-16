
package com.bank_project.loan;

import com.bank_project.account.domain.Account;
import com.bank_project.custumer.Custumer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.bank_project.auth.JwtService;
import com.bank_project.user.CustomUserDetailsService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanService loanService;

    @MockitoBean
    private LoanMapper loanMapper;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;


    private LoanResponse createResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getCustomer() != null ? loan.getCustomer().getId() : null,
                loan.getAccount() != null ? loan.getAccount().getId() : null,
                loan.getAmount(),
                loan.getInterestRate(),
                loan.getInstallments(),
                loan.getStatus(),
                loan.getCreatedAt()
        );
    }

    @Test
    void shouldReturn201WhenLoanIsCreated() throws Exception {

        Custumer customer = new Custumer();
        customer.setId(1L);

        Account account = new Account();
        account.setId(2L);
        account.setCustomer(customer);

        LoanRequest request = new LoanRequest(
                2L,
                new BigDecimal("4000.00"),
                12
        );

        Loan loan = new Loan(
                1L,
                customer,
                account,
                request.amount(),
                new BigDecimal("2.5"),
                request.installments(),
                "PENDING",
                LocalDateTime.now()
        );

        when(loanService.save(request)).thenReturn(loan);
        when(loanMapper.toResponse(loan)).thenReturn(createResponse(loan));

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "accountId": 2,
                                "amount": 4000.00,
                                "installments": 12
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(4000.00))
                .andExpect(jsonPath("$.interestRate").value(2.5))
                .andExpect(jsonPath("$.installments").value(12))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturn200WhenGetAllLoans() throws Exception {

        Loan loan = new Loan();
        loan.setId(1L);
        loan.setAmount(new BigDecimal("4000.00"));
        loan.setInterestRate(new BigDecimal("2.5"));
        loan.setInstallments(12);
        loan.setStatus("PENDING");

        when(loanService.findAll()).thenReturn(List.of(loan));
        when(loanMapper.toResponse(loan)).thenReturn(createResponse(loan));

        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].amount").value(4000.00))
                .andExpect(jsonPath("$[0].interestRate").value(2.5))
                .andExpect(jsonPath("$[0].installments").value(12))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void shouldReturn200WhenGetId() throws Exception {

        Account account = new Account();
        account.setId(2L);

        Custumer customer = new Custumer();
        customer.setId(1L);

        Loan loan = new Loan();
        loan.setId(1L);
        loan.setAccount(account);
        loan.setCustomer(customer);
        loan.setAmount(new BigDecimal("1000.00"));
        loan.setInstallments(24);
        loan.setInterestRate(new BigDecimal("2.5"));
        loan.setStatus("APPROVED");

        when(loanService.findById(1L)).thenReturn(Optional.of(loan));
        when(loanMapper.toResponse(loan)).thenReturn(createResponse(loan));

        mockMvc.perform(get("/api/loans/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(1000.00))
                .andExpect(jsonPath("$.installments").value(24))
                .andExpect(jsonPath("$.interestRate").value(2.5))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void shouldReturn204WhenDelete() throws Exception {

        mockMvc.perform(delete("/api/loans/1"))
                .andExpect(status().isNoContent());

        verify(loanService).delete(1L);
    }

    @Test
    void shouldReturn200WhenUpdated() throws Exception {

        Loan loan = new Loan();
        loan.setId(1L);
        loan.setAmount(new BigDecimal("1000.00"));
        loan.setInstallments(24);
        loan.setInterestRate(new BigDecimal("2.5"));
        loan.setStatus("PENDING");

        when(loanService.update(eq(1L), any(LoanUpdateRequest.class)))
                .thenReturn(loan);

        when(loanMapper.toResponse(loan)).thenReturn(createResponse(loan));

        mockMvc.perform(put("/api/loans/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "amount": 1000.00,
                                "installments": 24
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.installments").value(24))
                .andExpect(jsonPath("$.amount").value(1000.00))
                .andExpect(jsonPath("$.interestRate").value(2.5));

        verify(loanService).update(
                eq(1L),
                any(LoanUpdateRequest.class)
        );
    }

    @Test
    void shouldReturn200WhenApproved() throws Exception {

        Loan loan = new Loan();
        loan.setId(1L);
        loan.setStatus("APPROVED");
        loan.setAmount(new BigDecimal("1000.00"));

        when(loanService.approve(1L)).thenReturn(loan);
        when(loanMapper.toResponse(loan)).thenReturn(createResponse(loan));

        mockMvc.perform(patch("/api/loans/1/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.amount").value(1000.00));
    }

    @Test
    void shouldReturn200WhenRejected() throws Exception {

        Loan loan = new Loan();
        loan.setId(1L);
        loan.setStatus("REJECTED");
        loan.setAmount(new BigDecimal("1000.00"));

        when(loanService.reject(1L)).thenReturn(loan);
        when(loanMapper.toResponse(loan)).thenReturn(createResponse(loan));

        mockMvc.perform(patch("/api/loans/1/reject"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.amount").value(1000.00));
    }

    @Test
    void shouldReturn404WhenLoanIsNotFound() throws Exception {

        when(loanService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/loans/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenLoanRequestIsInvalid() throws Exception {

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "accountId": 2,
                                "amount": -100.00,
                                "installments": 12
                            }
                            """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenLoanUpdateRequestIsInvalid() throws Exception {

        mockMvc.perform(put("/api/loans/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "amount": 1000.00,
                                "installments": 0
                            }
                            """))
                .andExpect(status().isBadRequest());
    }
}
