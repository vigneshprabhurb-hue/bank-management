package com.management.bank.bankmanagement.dto;

import com.management.bank.bankmanagement.entity.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private Long userId;
    private TransactionType type;
    private Double amount;
    private Long targetUserId;
    private Double balanceAfter;
    private LocalDateTime timestamp;
    private String description;
}
