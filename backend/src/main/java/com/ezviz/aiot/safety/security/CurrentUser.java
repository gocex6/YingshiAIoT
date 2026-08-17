package com.ezviz.aiot.safety.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CurrentUser {

    public Optional<AuthenticatedUser> get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            return Optional.empty();
        }
        return Optional.of(user);
    }

    public Long userIdOrNull() {
        return get().map(AuthenticatedUser::id).orElse(null);
    }

    public Long projectIdOrNull() {
        return get().map(AuthenticatedUser::projectId).orElse(null);
    }
}
