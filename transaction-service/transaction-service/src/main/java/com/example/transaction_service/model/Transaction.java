package com.example.transaction_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Customer ID must not be null")
    private Long customerId;

    @NotNull(message = "Account ID must not be null")
    private Long accountId;

    @NotNull(message = "Amount must not be null")
    @Positive(message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Type must not be blank") // CREDIT / DEBIT
    private String type;

    private LocalDateTime timestamp;

    @PrePersist
    protected void timestamp() {
        this.timestamp = LocalDateTime.now();
    }
}


