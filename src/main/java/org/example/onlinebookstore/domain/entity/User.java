package org.example.onlinebookstore.domain.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String email;

    @Column(precision = 10, scale = 2)
    private BigDecimal balance;

    private String role;

    @Column(name = "create_time")
    private LocalDateTime createTime;
}

