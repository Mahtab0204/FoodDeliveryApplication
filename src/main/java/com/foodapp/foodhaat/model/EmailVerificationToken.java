package com.foodapp.foodhaat.model;

import java.util.Date;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class EmailVerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    private String code;

    @Temporal(TemporalType.TIMESTAMP)
    private Date expiryTime;

    private boolean used = false;

    // REGISTER or RESET_PASSWORD
    private String type;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}