package com.foodapp.foodhaat.model;

import java.util.Date;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // notification যে user কে যাবে
    @ManyToOne
    @JoinColumn(name = "recipient_id")
    private User customer;

    // কোন restaurant থেকে notification এসেছে (optional)
    @ManyToOne
    private Restaurant restaurant;

    private String title;
    private String type;
    private String message;

    @Temporal(TemporalType.TIMESTAMP)
    private Date sentAt;

    private boolean readStatus = false;
}