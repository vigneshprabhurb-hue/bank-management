package com.management.bank.bankmanagement.serviceimpl;

import com.management.bank.bankmanagement.dto.TransactionRequest;
import com.management.bank.bankmanagement.dto.TransactionResponse;
import com.management.bank.bankmanagement.entity.Transaction;
import com.management.bank.bankmanagement.entity.User;
import com.management.bank.bankmanagement.repository.TransactionRepository;
import com.management.bank.bankmanagement.repository.UserRepository;
import com.management.bank.bankmanagement.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TransactionServiceImpl implements TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private KafkaTemplate<String, Transaction> kafkaTemplate;

    @Transactional
    public TransactionResponse processTransaction(String username, TransactionRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Transaction transaction = new Transaction();
        transaction.setUserId(user.getId());
        transaction.setType(request.getType());
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription());
        
        switch (request.getType()) {
            case DEPOSIT:
                user.setBalance(user.getBalance() + request.getAmount());
                break;
                
            case WITHDRAW:
                if (user.getBalance() < request.getAmount()) {
                    throw new RuntimeException("Insufficient balance");
                }
                user.setBalance(user.getBalance() - request.getAmount());
                break;
                
            case TRANSFER:
                if (request.getTargetUserId() == null) {
                    throw new RuntimeException("Target user ID is required for transfer");
                }
                if (user.getBalance() < request.getAmount()) {
                    throw new RuntimeException("Insufficient balance");
                }
                
                User targetUser = userRepository.findById(request.getTargetUserId())
                        .orElseThrow(() -> new RuntimeException("Target user not found"));
                
                user.setBalance(user.getBalance() - request.getAmount());
                targetUser.setBalance(targetUser.getBalance() + request.getAmount());
                
                transaction.setTargetUserId(targetUser.getId());
                userRepository.save(targetUser);
                break;
        }
        
        transaction.setBalanceAfter(user.getBalance());
        userRepository.save(user);
        kafkaTemplate.send("bank-transactions", transaction);
        
        return mapToResponse(transaction);
    }
    
    public List<TransactionResponse> getUserTransactions(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return transactionRepository.findByUserIdOrTargetUserIdOrderByTimestampDesc(user.getId(), user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public Map<Long, Double> getHighestTransactionPerUser() {
        List<Transaction> allTransactions = transactionRepository.findAll();
        return allTransactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getUserId,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(Comparator.comparing(Transaction::getAmount)),
                                opt -> opt.map(Transaction::getAmount).orElse(0.0)
                        )
                ));
    }
    private TransactionResponse mapToResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getUserId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getTargetUserId(),
                transaction.getBalanceAfter(),
                transaction.getTimestamp(),
                transaction.getDescription()
        );
    }
}
