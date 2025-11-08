package com.example.transaction_service.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {

    private Long id;
    private Long customerId;
    private Long accountId;
    private BigDecimal amount;
    private String type; // CREDIT / DEBIT
    private LocalDateTime timestamp;
}
