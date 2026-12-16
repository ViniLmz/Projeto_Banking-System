
package com.bank_project.transfer;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.bank_project.account.domain.Account;
import com.bank_project.account.infra.AccountRepository;
import com.bank_project.account.domain.AccountStatus;
import com.bank_project.audit.AuditLogService;
import com.bank_project.exception.*;
import com.bank_project.ledger.LedgerService;
import com.bank_project.user.CurrentUserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private static final Logger log =
            LoggerFactory.getLogger(TransferService.class);

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final CurrentUserService currentUserService;
    private final LedgerService ledgerService;
    private final AuditLogService auditLogService;

    public TransferService(
            AccountRepository accountRepository,
            TransferRepository transferRepository,
            CurrentUserService currentUserService,
            LedgerService ledgerService,
            AuditLogService auditLogService) {

        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.currentUserService = currentUserService;
        this.ledgerService = ledgerService;
        this.auditLogService = auditLogService;
    }

    private Account findSourceAccountForCurrentUser(Long id) {

        if (currentUserService.isAdmin()) {
            return accountRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Source account not found with id: " + id));
        }

        Long customerId = currentUserService.getCurrentCustomerId();

        return accountRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source account not found with id: " + id));
    }

    @Transactional
    public Transfer transfer(String idempotencyKey, TransferRequest request) {

        log.debug(
                "Processing transfer request. sourceAccountId={}, targetAccountId={}",
                request.sourceAccountId(),
                request.targetAccountId()
        );

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            log.warn("Transfer rejected: idempotency key is missing");
            throw new IllegalArgumentException("Idempotency-Key cannot be blank");
        }

        findSourceAccountForCurrentUser(request.sourceAccountId());

        Optional<Transfer> existingTransfer =
                transferRepository.findByIdempotencyKey(idempotencyKey);

        if (existingTransfer.isPresent()) {

            Transfer existing = existingTransfer.get();

            boolean sameSource = existing.getSourceAccount().getId()
                    .equals(request.sourceAccountId());

            boolean sameTarget = existing.getTargetAccount().getId()
                    .equals(request.targetAccountId());

            boolean sameAmount = existing.getAmount()
                    .compareTo(request.amount()) == 0;

            if (!sameSource || !sameTarget || !sameAmount) {

                log.warn(
                        "Transfer rejected: idempotency key reused with different data"
                );

                throw new IdempotencyKeyConflictException(
                        "Idempotency key already used with different transfer data"
                );
            }

            log.info(
                    "Returning existing transfer. transferId={}",
                    existing.getId()
            );

            return existing;
        }

        List<Account> lockedAccounts = accountRepository.findAllByIdsWithLock(
                List.of(request.sourceAccountId(), request.targetAccountId())
        );

        Map<Long, Account> accountsById = lockedAccounts.stream()
                .collect(Collectors.toMap(Account::getId, Function.identity()));

        Account source = accountsById.get(request.sourceAccountId());

        if (source == null || (!currentUserService.isAdmin()
                && !source.getCustomer().getId()
                .equals(currentUserService.getCurrentCustomerId()))) {

            throw new ResourceNotFoundException(
                    "Source account not found with id: " + request.sourceAccountId());
        }

        Account target = accountsById.get(request.targetAccountId());

        if (target == null) {
            throw new ResourceNotFoundException(
                    "Target account not found with id: " + request.targetAccountId());
        }

        if (source.getId().equals(target.getId())) {
            throw new SameAccountTransferException(
                    "Source and target accounts must be different");
        }

        if (source.getStatus() == AccountStatus.BLOCKED) {
            log.warn(
                    "Transfer rejected: source account is blocked. accountId={}",
                    source.getId()
            );

            throw new BlockedAccountException("Source account is blocked");
        }

        if (target.getStatus() == AccountStatus.BLOCKED) {
            log.warn(
                    "Transfer rejected: target account is blocked. accountId={}",
                    target.getId()
            );

            throw new BlockedAccountException("Target account is blocked");
        }

        if (source.getBalance().compareTo(request.amount()) < 0) {
            log.warn(
                    "Transfer rejected: insufficient balance. sourceAccountId={}",
                    source.getId()
            );

            throw new InsufficientBalanceException("Insufficient balance");
        }

        source.setBalance(source.getBalance().subtract(request.amount()));
        target.setBalance(target.getBalance().add(request.amount()));

        accountRepository.save(source);
        accountRepository.save(target);

        Transfer transfer = new Transfer(
                null,
                source,
                target,
                request.amount(),
                LocalDateTime.now(),
                "COMPLETED",
                idempotencyKey
        );

        Transfer savedTransfer = transferRepository.save(transfer);

        ledgerService.recordTransfer(savedTransfer);

        auditLogService.log(
                "TRANSFER",
                "TRANSFER",
                savedTransfer.getId().toString(),
                "Transfer from account "
                        + source.getAccountNumber()
                        + " to account "
                        + target.getAccountNumber()
        );

        log.info(
                "Transfer processed. transferId={}, sourceAccountId={}, targetAccountId={}",
                savedTransfer.getId(),
                source.getId(),
                target.getId()
        );

        return savedTransfer;
    }

    public List<Transfer> findAll() {

        if (currentUserService.isAdmin()) {
            return transferRepository.findAll();
        }

        Long customerId = currentUserService.getCurrentCustomerId();

        return transferRepository
                .findBySourceAccount_Customer_IdOrTargetAccount_Customer_Id(
                        customerId,
                        customerId
                );
    }
}
