package com.foodapp.foodhaat.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodapp.foodhaat.model.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {

}
