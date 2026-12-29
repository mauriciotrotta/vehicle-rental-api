package com.ironhack.vehiclerental.dto.customer;

import com.ironhack.vehiclerental.model.Customer;

public record CustomerResponse(Long id, String fullName, String phone, String driverLicense, String email) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFullName(), customer.getPhone(),
                customer.getDriverLicense(), customer.getUser().getEmail());
    }
}
