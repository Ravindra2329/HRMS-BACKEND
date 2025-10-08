package com.example.hrms.seed.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

/** Lightweight principal exposed in @AuthenticationPrincipal. */
public class AuthUser implements UserDetails {
    private final String idOrUsername;
    private final String email;
    private final Collection<? extends GrantedAuthority> authorities;

    public AuthUser(String idOrUsername, String email,
                    Collection<? extends GrantedAuthority> authorities) {
        this.idOrUsername = idOrUsername;
        this.email = email;
        this.authorities = authorities;
    }

    public String getId() { return idOrUsername; }
    public String getEmail() { return email; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword() { return "N/A"; }
    @Override public String getUsername() { return idOrUsername; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}
