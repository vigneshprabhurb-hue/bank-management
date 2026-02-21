package com.management.bank.bankmanagement.service;

import com.management.bank.bankmanagement.dto.TransactionRequest;
import com.management.bank.bankmanagement.dto.TransactionResponse;
import com.management.bank.bankmanagement.entity.Transaction;

import java.util.List;
import java.util.Map;

public interface TransactionService {
    TransactionResponse processTransaction(String username, TransactionRequest request);
    List<TransactionResponse> getUserTransactions(String username);
    Map<Long, Double> getHighestTransactionPerUser();
}
