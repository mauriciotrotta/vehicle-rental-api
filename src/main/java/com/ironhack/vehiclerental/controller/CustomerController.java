package com.ironhack.vehiclerental.controller;

import com.ironhack.vehiclerental.dto.customer.CustomerRequest;
import com.ironhack.vehiclerental.dto.customer.CustomerResponse;
import com.ironhack.vehiclerental.security.CurrentUser;
import com.ironhack.vehiclerental.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Customers are created through POST /api/auth/register, so there is no POST here.
 * A customer can read and update their own profile, admins can manage every profile.
 */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<CustomerResponse> getAll() {
        return customerService.findAll();
    }

    @GetMapping("/me")
    public CustomerResponse getMine(Authentication authentication) {
        return customerService.findMine(CurrentUser.email(authentication));
    }

    @GetMapping("/{id}")
    public CustomerResponse getById(@PathVariable Long id, Authentication authentication) {
        return customerService.findById(id, CurrentUser.email(authentication), CurrentUser.isAdmin(authentication));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id,
                                   @Valid @RequestBody CustomerRequest request,
                                   Authentication authentication) {
        return customerService.update(id, request, CurrentUser.email(authentication),
                CurrentUser.isAdmin(authentication));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        customerService.delete(id);
    }
}
