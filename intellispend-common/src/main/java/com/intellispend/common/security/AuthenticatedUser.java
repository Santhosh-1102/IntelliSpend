package com.intellispend.common.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public record AuthenticatedUser(
        Long userId,
        String email,
        List<String> roles
) {
    public Collection<? extends GrantedAuthority> authorities() {
        return roles.stream().map(SimpleGrantedAuthority::new).toList();
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
