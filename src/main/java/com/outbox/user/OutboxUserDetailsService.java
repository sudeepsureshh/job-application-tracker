package com.outbox.user;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OutboxUserDetailsService implements UserDetailsService {

    private final UserRepository users;

    public OutboxUserDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return users.findByUsernameIgnoreCase(username)
                .map(OutboxPrincipal::new)
                // Deliberately vague: saying "no such user" tells an attacker
                // which usernames exist.
                .orElseThrow(() -> new UsernameNotFoundException("Bad credentials"));
    }
}
