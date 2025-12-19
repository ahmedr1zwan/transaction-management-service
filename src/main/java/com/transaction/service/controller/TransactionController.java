package com.transaction.service.controller;

import com.transaction.service.dto.TransactionRequest;
import com.transaction.service.dto.TransactionResponse;
import com.transaction.service.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@Tag(name = "Transaction Management", description = "APIs for processing transactions and viewing transaction history")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @Autowired
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }
    
    @Operation(summary = "Process a transaction", description = "Processes a DEPOSIT, WITHDRAWAL, or TRANSFER transaction")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Transaction processed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid transaction or insufficient funds"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @PostMapping
    public ResponseEntity<TransactionResponse> processTransaction(
            @Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = transactionService.processTransaction(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @Operation(summary = "Get transaction history", description = "Retrieves all transactions for a given account number")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transaction history retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(
            @PathVariable String accountNumber) {
        List<TransactionResponse> history = transactionService.getTransactionHistory(accountNumber);
        return ResponseEntity.ok(history);
    }
    
    @Operation(summary = "Get paginated transaction history", description = "Retrieves paginated transaction history for a given account number")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transaction history retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Account not found")
    })
    @GetMapping("/history/{accountNumber}/paged")
    public ResponseEntity<Page<TransactionResponse>> getTransactionHistoryPaged(
            @PathVariable String accountNumber,
            @PageableDefault(size = 20) Pageable pageable) {
        Page<TransactionResponse> history = transactionService.getTransactionHistory(accountNumber, pageable);
        return ResponseEntity.ok(history);
    }
}

