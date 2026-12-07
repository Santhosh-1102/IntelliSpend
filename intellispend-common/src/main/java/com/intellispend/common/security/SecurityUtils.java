package com.intellispend.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.intellispend.common.exception.UnauthorizedAccessException;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static AuthenticatedUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new UnauthorizedAccessException("Authenticated user not found in security context");
        }
        return user;
    }

    public static Long currentUserId() {
        return currentUser().userId();
    }

    public static void assertOwnerOrAdmin(Long ownerUserId) {
        AuthenticatedUser user = currentUser();
        if (!user.userId().equals(ownerUserId) && !user.hasRole("ROLE_ADMIN")) {
            throw new UnauthorizedAccessException("You are not authorized to access this resource");
        }
    }
}
