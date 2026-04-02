package com.foodapp.foodhaat.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.foodapp.foodhaat.domain.USER_ROLE;
import com.foodapp.foodhaat.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // pending restaurant owners (waiting for approval)
    @Query("SELECT u FROM User u WHERE u.status = 'PENDING' AND u.role = com.foodapp.foodhaat.domain.USER_ROLE.ROLE_RESTAURANT_OWNER")
    List<User> getPendingRestaurantOwners();

    // find users by role (customer / owner / admin)
    List<User> findByRole(USER_ROLE role);

    // find user by email
    Optional<User> findByEmail(String email);

}