package com.transaction.service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class RootController {
    
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> getApiInfo() {
        Map<String, Object> apiInfo = new HashMap<>();
        apiInfo.put("service", "Transaction Management Service");
        apiInfo.put("version", "1.0.0");
        apiInfo.put("status", "running");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("POST /api/accounts", "Create a new account");
        endpoints.put("GET /api/accounts/{id}", "Get account by ID");
        endpoints.put("GET /api/accounts/number/{accountNumber}", "Get account by account number");
        endpoints.put("POST /api/transactions", "Process a transaction (DEPOSIT, WITHDRAWAL, TRANSFER)");
        endpoints.put("GET /api/transactions/history/{accountNumber}", "Get transaction history for an account");
        endpoints.put("GET /api/transactions/history/{accountNumber}/paged", "Get paginated transaction history");
        
        apiInfo.put("endpoints", endpoints);
        apiInfo.put("swagger-ui", "http://localhost:8080/swagger-ui/index.html");
        apiInfo.put("api-docs", "http://localhost:8080/api-docs");
        
        return ResponseEntity.ok(apiInfo);
    }
}

