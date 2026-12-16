
package com.bank_project.loan;

import com.bank_project.account.domain.Account;
import com.bank_project.account.infra.AccountRepository;
import com.bank_project.audit.AuditLogService;
import com.bank_project.custumer.Custumer;
import com.bank_project.custumer.CustumerRepository;
import com.bank_project.exception.InvalidLoanStatusException;
import com.bank_project.exception.ResourceNotFoundException;
import com.bank_project.ledger.LedgerService;
import com.bank_project.user.CurrentUserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LoanService {

    private static final Logger log =
            LoggerFactory.getLogger(LoanService.class);

    private static final BigDecimal INTEREST_RATE =
            new BigDecimal("2.00");

    private final LoanRepository loanRepository;
    private final CustumerRepository custumerRepository;
    private final AccountRepository accountRepository;
    private final CurrentUserService currentUserService;
    private final AuditLogService auditLogService;
    private final LedgerService ledgerService;

    public LoanService(
            LoanRepository loanRepository,
            CustumerRepository custumerRepository,
            AccountRepository accountRepository,
            CurrentUserService currentUserService,
            AuditLogService auditLogService,
            LedgerService ledgerService
    ) {
        this.loanRepository = loanRepository;
        this.custumerRepository = custumerRepository;
        this.accountRepository = accountRepository;
        this.currentUserService = currentUserService;
        this.auditLogService = auditLogService;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public Loan save(LoanRequest request) {

        log.debug("Processing loan request. accountId={}", request.accountId());

        if (currentUserService.isAdmin()) {
            log.warn("Loan request rejected: administrator attempted to request a loan");

            throw new AccessDeniedException(
                    "Administrators cannot request loans through this operation"
            );
        }

        Long customerId = currentUserService.getCurrentCustomerId();

        Custumer customer = custumerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found")
                );

        Account account = accountRepository.findByIdAndCustomerId(
                request.accountId(),
                customerId
        ).orElseThrow(() ->
                new ResourceNotFoundException("Account not found")
        );

        if (!"ACTIVE".equals(account.getStatus().name())) {
            log.warn(
                    "Loan request rejected: account is not active. accountId={}",
                    account.getId()
            );

            throw new IllegalArgumentException(
                    "Account must be active to request a loan"
            );
        }

        Loan loan = new Loan(
                null,
                customer,
                account,
                request.amount(),
                INTEREST_RATE,
                request.installments(),
                "PENDING",
                LocalDateTime.now()
        );

        Loan savedLoan = loanRepository.save(loan);

        log.info(
                "Loan requested successfully. loanId={}, customerId={}, accountId={}",
                savedLoan.getId(),
                customerId,
                account.getId()
        );

        return savedLoan;
    }

    public List<Loan> findAll() {

        log.debug("Fetching loans");

        if (currentUserService.isAdmin()) {

            List<Loan> loans = loanRepository.findAll();

            log.info("All loans retrieved. count={}", loans.size());

            return loans;
        }

        Long customerId = currentUserService.getCurrentCustomerId();

        List<Loan> loans = loanRepository.findByCustomerId(customerId);

        log.info(
                "Customer loans retrieved. customerId={}, count={}",
                customerId,
                loans.size()
        );

        return loans;
    }

    public Optional<Loan> findById(Long id) {

        log.debug("Searching loan. loanId={}", id);

        if (currentUserService.isAdmin()) {
            return loanRepository.findById(id);
        }

        Long customerId = currentUserService.getCurrentCustomerId();

        return loanRepository.findByIdAndCustomerId(id, customerId);
    }

    @Transactional
    public Loan update(Long id, LoanUpdateRequest request) {

        Loan loan = findLoanForCurrentUserWithLock(id);

        if (!loan.getStatus().equals("PENDING")) {
            log.warn(
                    "Loan update rejected: loan is not pending. loanId={}, status={}",
                    id,
                    loan.getStatus()
            );

            throw new InvalidLoanStatusException("Loan is not pending");
        }

        loan.setAmount(request.amount());
        loan.setInstallments(request.installments());

        Loan updatedLoan = loanRepository.save(loan);

        log.info("Loan updated successfully. loanId={}", id);

        return updatedLoan;
    }

    @Transactional
    public void delete(Long id) {

        Loan loan = findLoanForCurrentUserWithLock(id);

        if (!loan.getStatus().equals("PENDING")) {
            log.warn(
                    "Loan deletion rejected: loan is not pending. loanId={}, status={}",
                    id,
                    loan.getStatus()
            );

            throw new InvalidLoanStatusException(
                    "Only pending loans can be deleted"
            );
        }

        loanRepository.delete(loan);

        log.info("Loan deleted successfully. loanId={}", id);
    }

    @Transactional
    public Loan approve(Long id) {

        if (!currentUserService.isAdmin()) {
            log.warn("Loan approval rejected: non-admin attempted approval. loanId={}", id);

            throw new AccessDeniedException(
                    "Only administrators can approve loans"
            );
        }

        Loan loan = loanRepository.findByIdWithLock(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Loan not found")
                );

        if (!loan.getStatus().equals("PENDING")) {
            log.warn(
                    "Loan approval rejected: loan is not pending. loanId={}, status={}",
                    id,
                    loan.getStatus()
            );

            throw new InvalidLoanStatusException("Loan is not pending");
        }

        Account account = accountRepository.findByIdWithLock(
                loan.getAccount().getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Account not found")
        );

        BigDecimal newBalance =
                account.getBalance().add(loan.getAmount());

        account.setBalance(newBalance);

        ledgerService.recordDeposit(account, loan.getAmount());

        loan.setStatus("APPROVED");

        accountRepository.save(account);
        Loan savedLoan = loanRepository.save(loan);

        auditLogService.log(
                "LOAN_APPROVED",
                "LOAN",
                savedLoan.getId().toString(),
                "Loan approved for customer " + savedLoan.getCustomer().getId()
        );

        log.info(
                "Loan approved successfully. loanId={}, customerId={}, accountId={}",
                savedLoan.getId(),
                savedLoan.getCustomer().getId(),
                account.getId()
        );

        return savedLoan;
    }

    @Transactional
    public Loan reject(Long id) {

        if (!currentUserService.isAdmin()) {
            log.warn("Loan rejection denied: non-admin attempted rejection. loanId={}", id);

            throw new AccessDeniedException(
                    "Only administrators can reject loans"
            );
        }

        Loan loan = loanRepository.findByIdWithLock(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Loan not found")
                );

        if (!loan.getStatus().equals("PENDING")) {
            log.warn(
                    "Loan rejection failed: loan is not pending. loanId={}, status={}",
                    id,
                    loan.getStatus()
            );

            throw new InvalidLoanStatusException("Loan is not pending");
        }

        loan.setStatus("REJECTED");

        Loan savedLoan = loanRepository.save(loan);

        auditLogService.log(
                "LOAN_REJECTED",
                "LOAN",
                savedLoan.getId().toString(),
                "Loan rejected for customer " + savedLoan.getCustomer().getId()
        );

        log.info(
                "Loan rejected successfully. loanId={}, customerId={}",
                savedLoan.getId(),
                savedLoan.getCustomer().getId()
        );

        return savedLoan;
    }

    private Loan findLoanForCurrentUserWithLock(Long id) {

        if (currentUserService.isAdmin()) {
            return loanRepository.findByIdWithLock(id)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Loan not found")
                    );
        }

        Long customerId = currentUserService.getCurrentCustomerId();

        return loanRepository.findByIdAndCustomerIdWithLock(
                id,
                customerId
        ).orElseThrow(() ->
                new ResourceNotFoundException("Loan not found")
        );
    }
}
