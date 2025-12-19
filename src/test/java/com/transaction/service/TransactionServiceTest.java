package com.transaction.service;

import com.transaction.service.dto.TransactionRequest;
import com.transaction.service.dto.TransactionResponse;
import com.transaction.service.enums.TransactionType;
import com.transaction.service.exception.InsufficientFundsException;
import com.transaction.service.exception.InvalidTransactionException;
import com.transaction.service.model.Account;
import com.transaction.service.repository.TransactionRepository;
import com.transaction.service.service.AccountService;
import com.transaction.service.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private TransactionService transactionService;

    private TransactionRequest depositRequest;
    private TransactionRequest withdrawalRequest;
    private Account account;

    @BeforeEach
    void setUp() {
        depositRequest = new TransactionRequest();
        depositRequest.setType(TransactionType.DEPOSIT);
        depositRequest.setAmount(new BigDecimal("500.00"));
        depositRequest.setAccountNumber("ACC001");
        depositRequest.setDescription("Test deposit");

        withdrawalRequest = new TransactionRequest();
        withdrawalRequest.setType(TransactionType.WITHDRAWAL);
        withdrawalRequest.setAmount(new BigDecimal("200.00"));
        withdrawalRequest.setAccountNumber("ACC001");
        withdrawalRequest.setDescription("Test withdrawal");

        account = new Account();
        account.setId(1L);
        account.setAccountNumber("ACC001");
        account.setBalance(new BigDecimal("1000.00"));
    }

    @Test
    @SuppressWarnings("null")
    void testProcessDeposit_Success() {
        when(accountService.getAccountEntityWithLock("ACC001")).thenReturn(account);
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.processTransaction(depositRequest);

        assertNotNull(response);
        assertEquals(TransactionType.DEPOSIT, response.getType());
        assertEquals(new BigDecimal("500.00"), response.getAmount());
        assertEquals(new BigDecimal("1500.00"), response.getBalanceAfter());
        verify(accountService, times(1)).updateAccountBalance(any(), eq(new BigDecimal("1500.00")));
    }

    @Test
    @SuppressWarnings("null")
    void testProcessWithdrawal_Success() {
        when(accountService.getAccountEntityWithLock("ACC001")).thenReturn(account);
        when(transactionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse response = transactionService.processTransaction(withdrawalRequest);

        assertNotNull(response);
        assertEquals(TransactionType.WITHDRAWAL, response.getType());
        assertEquals(new BigDecimal("200.00"), response.getAmount());
        assertEquals(new BigDecimal("800.00"), response.getBalanceAfter());
    }

    @Test
    @SuppressWarnings("null")
    void testProcessWithdrawal_InsufficientFunds() {
        withdrawalRequest.setAmount(new BigDecimal("2000.00"));
        when(accountService.getAccountEntityWithLock("ACC001")).thenReturn(account);

        assertThrows(InsufficientFundsException.class, () -> {
            transactionService.processTransaction(withdrawalRequest);
        });

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void testProcessTransaction_InvalidAccountNumber() {
        depositRequest.setAccountNumber(null);

        assertThrows(InvalidTransactionException.class, () -> {
            transactionService.processTransaction(depositRequest);
        });
    }

    @Test
    void testProcessTransaction_InvalidAmount() {
        depositRequest.setAmount(BigDecimal.ZERO);

        assertThrows(InvalidTransactionException.class, () -> {
            transactionService.processTransaction(depositRequest);
        });
    }
}

