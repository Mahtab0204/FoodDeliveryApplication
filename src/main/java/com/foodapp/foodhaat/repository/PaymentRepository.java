package com.foodapp.foodhaat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.foodapp.foodhaat.model.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

}
