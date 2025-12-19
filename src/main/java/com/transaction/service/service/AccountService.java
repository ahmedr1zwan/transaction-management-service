package com.transaction.service.service;

import com.transaction.service.dto.AccountRequest;
import com.transaction.service.dto.AccountResponse;
import com.transaction.service.exception.InvalidTransactionException;
import com.transaction.service.exception.ResourceNotFoundException;
import com.transaction.service.model.Account;
import com.transaction.service.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@Transactional
public class AccountService {
    
    private final AccountRepository accountRepository;
    
    @Autowired
    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
    
    public AccountResponse createAccount(AccountRequest request) {
        // Validate account number uniqueness
        if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new InvalidTransactionException(
                "Account with number " + request.getAccountNumber() + " already exists"
            );
        }
        
        Account account = new Account();
        account.setAccountNumber(request.getAccountNumber());
        account.setAccountHolderName(request.getAccountHolderName());
        account.setBalance(request.getInitialBalance() != null ? 
                          request.getInitialBalance() : BigDecimal.ZERO);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        
        Account savedAccount = accountRepository.save(account);
        return mapToResponse(savedAccount);
    }
    
    @Transactional(readOnly = true)
    @SuppressWarnings("null")
    public AccountResponse getAccountById(Long id) {
        Account account = accountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        return mapToResponse(account);
    }
    
    @Transactional(readOnly = true)
    public AccountResponse getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Account not found with number: " + accountNumber));
        return mapToResponse(account);
    }
    
    @Transactional(readOnly = true)
    public Account getAccountEntityByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Account not found with number: " + accountNumber));
    }
    
    @Transactional
    public Account getAccountEntityWithLock(String accountNumber) {
        return accountRepository.findByAccountNumberWithLock(accountNumber)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Account not found with number: " + accountNumber));
    }
    
    @Transactional
    public void updateAccountBalance(Account account, BigDecimal newBalance) {
        account.setBalance(newBalance);
        account.setUpdatedAt(LocalDateTime.now());
        accountRepository.save(account);
    }
    
    private AccountResponse mapToResponse(Account account) {
        return new AccountResponse(
            account.getId(),
            account.getAccountNumber(),
            account.getAccountHolderName(),
            account.getBalance(),
            account.getCreatedAt(),
            account.getUpdatedAt()
        );
    }
}

