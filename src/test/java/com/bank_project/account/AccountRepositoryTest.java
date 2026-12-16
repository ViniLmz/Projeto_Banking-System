package com.bank_project.account;

import com.bank_project.account.domain.Account;
import com.bank_project.account.domain.AccountStatus;
import com.bank_project.account.domain.AccountType;
import com.bank_project.account.infra.AccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class AccountRepositoryTest {

    @Autowired
    private AccountRepository repository;

    @Test
    void testFindAll() {
        Account account = createAccount("123456");

        repository.save(account);

        List<Account> result = repository.findAll();

        assertThat(result).contains(account);
    }


    @Test
    void testFindById() {
        Account account = repository.save(createAccount("123456"));

        var result = repository.findById(account.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(account.getId());
    }

    @Test
    void testNotFindById() {
        var result = repository.findById(999L);

        assertThat(result).isEmpty();
    }

    @Test
    void testDeleteById() {
        Account account = repository.save(createAccount("123456"));

        Long id = account.getId();

        repository.deleteById(id);

        assertThat(repository.existsById(id)).isFalse();
    }

    @Test
    void testExistsByAccountNumber() {
        Account account = repository.save(createAccount("123456"));

        var result = repository.existsByAccountNumber(
                account.getAccountNumber()
        );

        assertThat(result).isTrue();
    }

    @Test
    void existsByAccountNumberNotFound() {
        var result = repository.existsByAccountNumber("999999");

        assertThat(result).isFalse();
    }

    private Account createAccount(String accountNumber) {
        Account account = new Account();

        account.setAccountNumber(accountNumber);
        account.setBalance(new BigDecimal("4000.00"));
        account.setAccountType(AccountType.CHECKING);
        account.setStatus(AccountStatus.ACTIVE);

        return account;
    }
}