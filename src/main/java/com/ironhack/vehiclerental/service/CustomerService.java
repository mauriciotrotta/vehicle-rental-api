package com.ironhack.vehiclerental.service;

import com.ironhack.vehiclerental.dto.customer.CustomerRequest;
import com.ironhack.vehiclerental.dto.customer.CustomerResponse;
import com.ironhack.vehiclerental.exception.ConflictException;
import com.ironhack.vehiclerental.exception.ResourceNotFoundException;
import com.ironhack.vehiclerental.model.Customer;
import com.ironhack.vehiclerental.repository.AppUserRepository;
import com.ironhack.vehiclerental.repository.CustomerRepository;
import com.ironhack.vehiclerental.repository.RentalRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AppUserRepository appUserRepository;
    private final RentalRepository rentalRepository;

    public CustomerService(CustomerRepository customerRepository,
                           AppUserRepository appUserRepository,
                           RentalRepository rentalRepository) {
        this.customerRepository = customerRepository;
        this.appUserRepository = appUserRepository;
        this.rentalRepository = rentalRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        return customerRepository.findAll().stream().map(CustomerResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id, String requesterEmail, boolean isAdmin) {
        Customer customer = getCustomer(id);
        checkAccess(customer, requesterEmail, isAdmin);
        return CustomerResponse.from(customer);
    }

    @Transactional(readOnly = true)
    public CustomerResponse findMine(String requesterEmail) {
        return CustomerResponse.from(getByEmail(requesterEmail));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request, String requesterEmail, boolean isAdmin) {
        Customer customer = getCustomer(id);
        checkAccess(customer, requesterEmail, isAdmin);

        if (!customer.getDriverLicense().equalsIgnoreCase(request.driverLicense())
                && customerRepository.existsByDriverLicenseIgnoreCase(request.driverLicense())) {
            throw new ConflictException("A customer with this driver license already exists");
        }
        customer.setFullName(request.fullName());
        customer.setPhone(request.phone());
        customer.setDriverLicense(request.driverLicense());
        return CustomerResponse.from(customer);
    }

    /** Deletes the customer and its login account. Customers with rentals are kept for the records. */
    @Transactional
    public void delete(Long id) {
        Customer customer = getCustomer(id);
        if (rentalRepository.existsByCustomerId(id)) {
            throw new ConflictException("Customer " + id + " has rentals and cannot be deleted");
        }
        customerRepository.delete(customer);
        appUserRepository.delete(customer.getUser());
    }

    Customer getByEmail(String email) {
        return customerRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile for", email));
    }

    private Customer getCustomer(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    /** A customer may only read or change their own profile. Admins may access any profile. */
    private void checkAccess(Customer customer, String requesterEmail, boolean isAdmin) {
        if (!isAdmin && !customer.getUser().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedException("Not your profile");
        }
    }
}
