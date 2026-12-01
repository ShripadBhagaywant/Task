package com.demo.sheet.task.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {
    private final String configuredUsername;
    private final String passwordHash;
    public AppUserDetailsService(@Value("${app.auth.username}") String username,
                                 @Value("${app.auth.password}") String password,
                                 PasswordEncoder passwordEncoder) {
        this.configuredUsername = username;
        this.passwordHash = passwordEncoder.encode(password);
    }
    @Override public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (!configuredUsername.equals(username)) throw new UsernameNotFoundException("User not found");
        return User.withUsername(configuredUsername).password(passwordHash).roles("USER").build();
    }
}
