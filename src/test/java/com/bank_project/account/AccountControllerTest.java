
package com.bank_project.account;

import com.bank_project.account.aplication.AccountService;
import com.bank_project.account.domain.Account;
import com.bank_project.account.domain.AccountStatus;
import com.bank_project.account.domain.AccountType;
import com.bank_project.account.http.AccountController;
import com.bank_project.account.http.AccountMapper;
import com.bank_project.account.http.AccountRequest;
import com.bank_project.account.http.AccountResponse;
import com.bank_project.account.http.AccountUpdateRequest;
import com.bank_project.account.http.TransactionRequest;
import com.bank_project.auth.JwtService;
import com.bank_project.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.bank_project.user.CustomUserDetailsService;

@WebMvcTest(AccountController.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private AccountMapper accountMapper;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private Account createAccount() {
        Account account = new Account();
        account.setId(1L);
        account.setAccountNumber("123456");
        account.setBalance(new BigDecimal("4000.00"));
        account.setAccountType(AccountType.CHECKING);
        account.setStatus(AccountStatus.ACTIVE);
        return account;
    }

    private AccountResponse createAccountResponse() {
        return new AccountResponse(
                1L,
                "123456",
                new BigDecimal("4000.00"),
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                1L,
                1L
        );
    }

    @Test
    void shouldReturn201WhenCreate() throws Exception {
        Account account = createAccount();

        when(accountService.save(any(AccountRequest.class)))
                .thenReturn(account);
        when(accountMapper.toResponse(account))
                .thenReturn(createAccountResponse());

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "accountNumber": "123456",
                                    "accountType": "CHECKING",
                                    "customerId": 1
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturn200WhenDeposited() throws Exception {
        Account account = createAccount();

        when(accountService.deposit(eq(1L), any(TransactionRequest.class)))
                .thenReturn(account);
        when(accountMapper.toResponse(account))
                .thenReturn(createAccountResponse());

        mockMvc.perform(post("/api/accounts/1/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "amount": 4000
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn200WhenWithdraw() throws Exception {
        Account account = createAccount();

        when(accountService.withdraw(eq(1L), any(TransactionRequest.class)))
                .thenReturn(account);
        when(accountMapper.toResponse(account))
                .thenReturn(createAccountResponse());

        mockMvc.perform(post("/api/accounts/1/withdraw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "amount": 1000
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn200WhenUpdated() throws Exception {
        Account account = createAccount();

        when(accountService.update(eq(1L), any(AccountUpdateRequest.class)))
                .thenReturn(account);
        when(accountMapper.toResponse(account))
                .thenReturn(createAccountResponse());

        mockMvc.perform(put("/api/accounts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "accountType": "SAVINGS"
                                }
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn200WhenStatusUpdated() throws Exception {
        Account account = createAccount();
        account.setStatus(AccountStatus.BLOCKED);

        AccountResponse response = new AccountResponse(
                1L,
                "123456",
                new BigDecimal("4000.00"),
                AccountType.CHECKING,
                AccountStatus.BLOCKED,
                1L,
                1L
        );

        when(accountService.updateStatus(eq(1L), eq(AccountStatus.BLOCKED)))
                .thenReturn(account);
        when(accountMapper.toResponse(account))
                .thenReturn(response);

        mockMvc.perform(patch("/api/accounts/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "status": "BLOCKED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    void shouldReturn204WhenDeleted() throws Exception {
        mockMvc.perform(delete("/api/accounts/1"))
                .andExpect(status().isNoContent());

        verify(accountService).delete(1L);
    }

    @Test
    void shouldReturn200WhenGetAll() throws Exception {
        when(accountService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturn404WhenAccountNotFound() throws Exception {
        when(accountService.findById(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/accounts/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenDeletingAccountNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Account not found with id: 1"))
                .when(accountService).delete(1L);

        mockMvc.perform(delete("/api/accounts/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn200WhenGetById() throws Exception {
        Account account = createAccount();

        when(accountService.findById(1L))
                .thenReturn(Optional.of(account));
        when(accountMapper.toResponse(account))
                .thenReturn(createAccountResponse());

        mockMvc.perform(get("/api/accounts/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.accountNumber").value("123456"))
                .andExpect(jsonPath("$.balance").value(4000.00))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.appUserId").value(1));
    }
}
