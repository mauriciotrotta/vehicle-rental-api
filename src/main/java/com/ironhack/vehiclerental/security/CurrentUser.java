package com.ironhack.vehiclerental.security;

import org.springframework.security.core.Authentication;

/** Small helper to read who is calling from the authenticated token. */
public final class CurrentUser {

    private CurrentUser() {
    }

    /** The email stored as the token subject. */
    public static String email(Authentication authentication) {
        return authentication.getName();
    }

    public static boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
