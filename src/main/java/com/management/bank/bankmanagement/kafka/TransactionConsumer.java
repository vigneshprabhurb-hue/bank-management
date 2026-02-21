package com.management.bank.bankmanagement.kafka;

import com.management.bank.bankmanagement.entity.Transaction;
import com.management.bank.bankmanagement.repository.TransactionRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class TransactionConsumer {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @KafkaListener(topics = "bank-transactions", groupId = "bank-transaction-group")
    public void consumeTransaction(Transaction transaction) {
        log.info("Received transaction from Kafka: Type={}, Amount={}, UserId={}", 
                 transaction.getType(), transaction.getAmount(), transaction.getUserId());
        
        try {
            Transaction savedTransaction = transactionRepository.save(transaction);
            log.info("Transaction saved successfully with ID: {}", savedTransaction.getId());
        } catch (Exception e) {
            log.error("Error saving transaction to database: {}", e.getMessage(), e);
        }
    }
}
