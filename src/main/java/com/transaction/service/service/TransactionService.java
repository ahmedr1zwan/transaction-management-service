package com.transaction.service.service;

import com.transaction.service.dto.TransactionRequest;
import com.transaction.service.dto.TransactionResponse;
import com.transaction.service.enums.TransactionType;
import com.transaction.service.exception.InsufficientFundsException;
import com.transaction.service.exception.InvalidTransactionException;
import com.transaction.service.model.Account;
import com.transaction.service.model.Transaction;
import com.transaction.service.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    
    @Autowired
    public TransactionService(TransactionRepository transactionRepository, 
                             AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }
    
    public TransactionResponse processTransaction(TransactionRequest request) {
        validateTransactionRequest(request);
        
        Account account = accountService.getAccountEntityWithLock(request.getAccountNumber());
        Transaction transaction = new Transaction();
        transaction.setType(request.getType());
        transaction.setAmount(request.getAmount());
        transaction.setAccount(account);
        transaction.setDescription(request.getDescription());
        transaction.setTimestamp(LocalDateTime.now());
        
        BigDecimal newBalance;
        
        switch (request.getType()) {
            case DEPOSIT:
                newBalance = processDeposit(account, request.getAmount());
                break;
            case WITHDRAWAL:
                newBalance = processWithdrawal(account, request.getAmount());
                break;
            case TRANSFER:
                if (request.getTargetAccountNumber() == null || 
                    request.getTargetAccountNumber().isEmpty()) {
                    throw new InvalidTransactionException(
                        "Target account number is required for transfer transactions");
                }
                newBalance = processTransfer(account, request.getTargetAccountNumber(), 
                                           request.getAmount());
                transaction.setTargetAccount(
                    accountService.getAccountEntityByNumber(request.getTargetAccountNumber()));
                break;
            default:
                throw new InvalidTransactionException("Invalid transaction type: " + request.getType());
        }
        
        transaction.setBalanceAfter(newBalance);
        accountService.updateAccountBalance(account, newBalance);
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        return mapToResponse(savedTransaction);
    }
    
    private BigDecimal processDeposit(Account account, BigDecimal amount) {
        return account.getBalance().add(amount);
    }
    
    private BigDecimal processWithdrawal(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                "Insufficient funds. Current balance: " + account.getBalance() + 
                ", Required: " + amount);
        }
        return account.getBalance().subtract(amount);
    }
    
    private BigDecimal processTransfer(Account fromAccount, String targetAccountNumber, 
                                      BigDecimal amount) {
        if (fromAccount.getAccountNumber().equals(targetAccountNumber)) {
            throw new InvalidTransactionException(
                "Cannot transfer to the same account");
        }
        
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                "Insufficient funds for transfer. Current balance: " + fromAccount.getBalance() + 
                ", Required: " + amount);
        }
        
        Account targetAccount = accountService.getAccountEntityWithLock(targetAccountNumber);
        
        // Update target account balance
        BigDecimal targetNewBalance = targetAccount.getBalance().add(amount);
        accountService.updateAccountBalance(targetAccount, targetNewBalance);
        
        // Create transaction record for target account
        Transaction targetTransaction = new Transaction();
        targetTransaction.setType(TransactionType.DEPOSIT);
        targetTransaction.setAmount(amount);
        targetTransaction.setAccount(targetAccount);
        targetTransaction.setDescription("Transfer received from " + fromAccount.getAccountNumber());
        targetTransaction.setTimestamp(LocalDateTime.now());
        targetTransaction.setBalanceAfter(targetNewBalance);
        transactionRepository.save(targetTransaction);
        
        // Return new balance for source account
        return fromAccount.getBalance().subtract(amount);
    }
    
    private void validateTransactionRequest(TransactionRequest request) {
        if (request.getAccountNumber() == null || request.getAccountNumber().isEmpty()) {
            throw new InvalidTransactionException("Account number is required");
        }
        
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Transaction amount must be greater than 0");
        }
    }
    
    @Transactional(readOnly = true)
    public List<TransactionResponse> getTransactionHistory(String accountNumber) {
        Account account = accountService.getAccountEntityByNumber(accountNumber);
        List<Transaction> transactions = transactionRepository
            .findByAccountOrderByTimestampDesc(account);
        return transactions.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionHistory(String accountNumber, Pageable pageable) {
        Account account = accountService.getAccountEntityByNumber(accountNumber);
        Page<Transaction> transactions = transactionRepository
            .findByAccountOrderByTimestampDesc(account, pageable);
        return transactions.map(this::mapToResponse);
    }
    
    private TransactionResponse mapToResponse(Transaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setType(transaction.getType());
        response.setAmount(transaction.getAmount());
        response.setAccountNumber(transaction.getAccount().getAccountNumber());
        if (transaction.getTargetAccount() != null) {
            response.setTargetAccountNumber(transaction.getTargetAccount().getAccountNumber());
        }
        response.setDescription(transaction.getDescription());
        response.setTimestamp(transaction.getTimestamp());
        response.setBalanceAfter(transaction.getBalanceAfter());
        return response;
    }
}

