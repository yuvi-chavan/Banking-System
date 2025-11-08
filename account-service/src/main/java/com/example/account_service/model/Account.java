package com.example.account_service.model;

import jakarta.persistence.*;
import lombok.*;
//import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Account{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountNo; // must match mapper

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private BigDecimal balance;

    @Column(nullable = false)
    private String accountType;

    @Column(updatable = false)
    private LocalDateTime createdAt; // must match mapper

    private LocalDateTime updatedAt;  // must match mapper

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}




