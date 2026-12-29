package com.ironhack.vehiclerental.repository;

import com.ironhack.vehiclerental.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUserEmailIgnoreCase(String email);

    boolean existsByDriverLicenseIgnoreCase(String driverLicense);
}
