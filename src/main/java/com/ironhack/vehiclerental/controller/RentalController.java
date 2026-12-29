package com.ironhack.vehiclerental.controller;

import com.ironhack.vehiclerental.dto.rental.RentalRequest;
import com.ironhack.vehiclerental.dto.rental.RentalResponse;
import com.ironhack.vehiclerental.security.CurrentUser;
import com.ironhack.vehiclerental.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /** Admins get every rental, customers get only their own. */
    @GetMapping
    public List<RentalResponse> getAll(Authentication authentication) {
        return rentalService.findAll(CurrentUser.email(authentication), CurrentUser.isAdmin(authentication));
    }

    @GetMapping("/{id}")
    public RentalResponse getById(@PathVariable Long id, Authentication authentication) {
        return rentalService.findById(id, CurrentUser.email(authentication), CurrentUser.isAdmin(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RentalResponse create(@Valid @RequestBody RentalRequest request, Authentication authentication) {
        return rentalService.create(request, CurrentUser.email(authentication));
    }

    @PatchMapping("/{id}/cancel")
    public RentalResponse cancel(@PathVariable Long id, Authentication authentication) {
        return rentalService.cancel(id, CurrentUser.email(authentication), CurrentUser.isAdmin(authentication));
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasRole('ADMIN')")
    public RentalResponse complete(@PathVariable Long id) {
        return rentalService.complete(id);
    }
}
