package com.app.quantitymeasurement.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// Tells the other classes who is logged in.
@Component
public class CurrentUser {

    /** The email address of the person who sent this request. */
    public String email() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
