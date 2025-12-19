package com.transaction.service;

import com.transaction.service.dto.AccountRequest;
import com.transaction.service.dto.AccountResponse;
import com.transaction.service.exception.InvalidTransactionException;
import com.transaction.service.exception.ResourceNotFoundException;
import com.transaction.service.model.Account;
import com.transaction.service.repository.AccountRepository;
import com.transaction.service.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountService accountService;

    private AccountRequest accountRequest;
    private Account account;

    @BeforeEach
    void setUp() {
        accountRequest = new AccountRequest();
        accountRequest.setAccountNumber("ACC001");
        accountRequest.setAccountHolderName("John Doe");
        accountRequest.setInitialBalance(new BigDecimal("1000.00"));

        account = new Account();
        account.setId(1L);
        account.setAccountNumber("ACC001");
        account.setAccountHolderName("John Doe");
        account.setBalance(new BigDecimal("1000.00"));
    }

    @Test
    @SuppressWarnings("null")
    void testCreateAccount_Success() {
        when(accountRepository.existsByAccountNumber(any())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        AccountResponse response = accountService.createAccount(accountRequest);

        assertNotNull(response);
        assertEquals("ACC001", response.getAccountNumber());
        assertEquals("John Doe", response.getAccountHolderName());
        assertEquals(new BigDecimal("1000.00"), response.getBalance());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    @SuppressWarnings("null")
    void testCreateAccount_DuplicateAccountNumber() {
        when(accountRepository.existsByAccountNumber(any())).thenReturn(true);

        assertThrows(InvalidTransactionException.class, () -> {
            accountService.createAccount(accountRequest);
        });

        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void testGetAccountById_Success() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));

        AccountResponse response = accountService.getAccountById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("ACC001", response.getAccountNumber());
    }

    @Test
    void testGetAccountById_NotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            accountService.getAccountById(1L);
        });
    }

    @Test
    void testGetAccountByNumber_Success() {
        when(accountRepository.findByAccountNumber("ACC001")).thenReturn(Optional.of(account));

        AccountResponse response = accountService.getAccountByNumber("ACC001");

        assertNotNull(response);
        assertEquals("ACC001", response.getAccountNumber());
    }

    @Test
    void testGetAccountByNumber_NotFound() {
        when(accountRepository.findByAccountNumber("INVALID")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            accountService.getAccountByNumber("INVALID");
        });
    }
}

