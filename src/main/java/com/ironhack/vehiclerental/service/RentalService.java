package com.ironhack.vehiclerental.service;

import com.ironhack.vehiclerental.dto.rental.RentalRequest;
import com.ironhack.vehiclerental.dto.rental.RentalResponse;
import com.ironhack.vehiclerental.exception.BadRequestException;
import com.ironhack.vehiclerental.exception.ConflictException;
import com.ironhack.vehiclerental.exception.ResourceNotFoundException;
import com.ironhack.vehiclerental.model.Customer;
import com.ironhack.vehiclerental.model.Rental;
import com.ironhack.vehiclerental.model.RentalStatus;
import com.ironhack.vehiclerental.model.Vehicle;
import com.ironhack.vehiclerental.model.VehicleStatus;
import com.ironhack.vehiclerental.repository.CustomerRepository;
import com.ironhack.vehiclerental.repository.RentalRepository;
import com.ironhack.vehiclerental.repository.VehicleRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final CustomerRepository customerRepository;

    public RentalService(RentalRepository rentalRepository,
                         VehicleRepository vehicleRepository,
                         CustomerRepository customerRepository) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.customerRepository = customerRepository;
    }

    /** Admins see every rental. A customer sees only their own. */
    @Transactional(readOnly = true)
    public List<RentalResponse> findAll(String requesterEmail, boolean isAdmin) {
        List<Rental> rentals = isAdmin
                ? rentalRepository.findAll()
                : rentalRepository.findByCustomerId(customerOf(requesterEmail).getId());
        return rentals.stream().map(RentalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RentalResponse findById(Long id, String requesterEmail, boolean isAdmin) {
        Rental rental = getRental(id);
        checkAccess(rental, requesterEmail, isAdmin);
        return RentalResponse.from(rental);
    }

    @Transactional
    public RentalResponse create(RentalRequest request, String requesterEmail) {
        LocalDate today = LocalDate.now();
        if (request.startDate().isBefore(today)) {
            throw new BadRequestException("The start date cannot be in the past");
        }
        if (request.endDate().isBefore(request.startDate())) {
            throw new BadRequestException("The end date cannot be before the start date");
        }

        Customer customer = customerOf(requesterEmail);
        Vehicle vehicle = vehicleRepository.findById(request.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", request.vehicleId()));

        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            throw new ConflictException("The vehicle is in maintenance and cannot be rented");
        }
        if (rentalRepository.existsOverlapping(vehicle.getId(), RentalStatus.ACTIVE,
                request.startDate(), request.endDate())) {
            throw new ConflictException("The vehicle is already rented for part of this period");
        }

        // Both dates are included, so a one-day rental counts as one day
        long days = ChronoUnit.DAYS.between(request.startDate(), request.endDate()) + 1;
        BigDecimal totalPrice = vehicle.getDailyRate().multiply(BigDecimal.valueOf(days));

        Rental rental = new Rental(customer, vehicle, request.startDate(), request.endDate(), totalPrice);
        return RentalResponse.from(rentalRepository.save(rental));
    }

    /** Cancels an active rental. Owners can cancel their own, admins can cancel any. */
    @Transactional
    public RentalResponse cancel(Long id, String requesterEmail, boolean isAdmin) {
        Rental rental = getRental(id);
        checkAccess(rental, requesterEmail, isAdmin);
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new ConflictException("Only an active rental can be cancelled");
        }
        rental.setStatus(RentalStatus.CANCELLED);
        return RentalResponse.from(rental);
    }

    /** Admin only: marks the rental as returned. */
    @Transactional
    public RentalResponse complete(Long id) {
        Rental rental = getRental(id);
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new ConflictException("Only an active rental can be completed");
        }
        rental.setStatus(RentalStatus.COMPLETED);
        return RentalResponse.from(rental);
    }

    private Rental getRental(Long id) {
        return rentalRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rental", id));
    }

    private Customer customerOf(String email) {
        return customerRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new BadRequestException("Only customers can rent vehicles"));
    }

    private void checkAccess(Rental rental, String requesterEmail, boolean isAdmin) {
        if (!isAdmin && !rental.getCustomer().getUser().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new AccessDeniedException("Not your rental");
        }
    }
}
