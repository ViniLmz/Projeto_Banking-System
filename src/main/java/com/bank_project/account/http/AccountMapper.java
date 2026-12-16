package com.bank_project.account.http;

import com.bank_project.account.domain.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {

        Long appUserId = null;

        if (account.getCustomer() != null &&
                account.getCustomer().getAppUser() != null) {

            appUserId = account.getCustomer().getAppUser().getId();
        }

        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getAccountType(),
                account.getStatus(),
                account.getCustomer().getId(),
                appUserId
        );
    }
}