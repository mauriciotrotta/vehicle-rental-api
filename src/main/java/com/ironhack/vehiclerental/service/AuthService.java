package com.ironhack.vehiclerental.service;

import com.ironhack.vehiclerental.dto.auth.LoginRequest;
import com.ironhack.vehiclerental.dto.auth.RegisterRequest;
import com.ironhack.vehiclerental.dto.auth.TokenResponse;
import com.ironhack.vehiclerental.exception.ConflictException;
import com.ironhack.vehiclerental.model.AppUser;
import com.ironhack.vehiclerental.model.Customer;
import com.ironhack.vehiclerental.model.Role;
import com.ironhack.vehiclerental.repository.AppUserRepository;
import com.ironhack.vehiclerental.repository.CustomerRepository;
import com.ironhack.vehiclerental.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository,
                       CustomerRepository customerRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /** Self-registration always creates a USER with a customer profile. Admins are created separately. */
    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (appUserRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("An account with this email already exists");
        }
        if (customerRepository.existsByDriverLicenseIgnoreCase(request.driverLicense())) {
            throw new ConflictException("A customer with this driver license already exists");
        }

        AppUser user = appUserRepository.save(
                new AppUser(request.email(), passwordEncoder.encode(request.password()), Role.USER));
        customerRepository.save(
                new Customer(request.fullName(), request.phone(), request.driverLicense(), user));

        return issueToken(user);
    }

    public TokenResponse login(LoginRequest request) {
        // Throws BadCredentialsException when the email or password is wrong
        authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        AppUser user = appUserRepository.findByEmailIgnoreCase(request.email()).orElseThrow();
        return issueToken(user);
    }

    private TokenResponse issueToken(AppUser user) {
        return TokenResponse.bearer(jwtService.generateToken(user), jwtService.expiresInSeconds());
    }
}
