package com.outbox.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * One place that answers "who is asking?". Every service method takes the id
 * from here rather than from a request parameter — a user id that arrives in
 * the URL is a user id an attacker can change.
 */
@Component
public class CurrentUser {

    public Long id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof OutboxPrincipal principal)) {
            throw new IllegalStateException("No authenticated user in context");
        }
        return principal.getId();
    }

    public String username() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth == null ? null : auth.getName();
    }
}
