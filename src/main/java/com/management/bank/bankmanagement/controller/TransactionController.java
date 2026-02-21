package com.management.bank.bankmanagement.controller;

import com.management.bank.bankmanagement.dto.TransactionRequest;
import com.management.bank.bankmanagement.dto.TransactionResponse;
import com.management.bank.bankmanagement.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Bank transaction operations")
public class TransactionController {
    @Autowired
    TransactionService transactionService;
    
    @PostMapping
    @Operation(summary = "Process transaction", description = "Process DEPOSIT, WITHDRAW, or TRANSFER transaction")
    public ResponseEntity<TransactionResponse> processTransaction(
            Authentication authentication,
            @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(transactionService.processTransaction(authentication.getName(), request));
    }
    
    @GetMapping("/history")
    @Operation(summary = "Get transaction history", description = "Retrieve transaction history for current user")
    public ResponseEntity<List<TransactionResponse>> getTransactionHistory(Authentication authentication) {
        return ResponseEntity.ok(transactionService.getUserTransactions(authentication.getName()));
    }
    
    @GetMapping("/highest-per-user")
    @Operation(summary = "Get highest transaction per user", description = "Find highest transaction amount per user using Java Streams")
    public ResponseEntity<Map<Long, Double>> getHighestTransactionPerUser() {
        return ResponseEntity.ok(transactionService.getHighestTransactionPerUser());
    }
}
