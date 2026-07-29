package com.outbox.config;

import com.outbox.user.User;
import com.outbox.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates the first account on startup from environment variables, and adopts
 * any rows that predate the users table.
 *
 * Reading the password from the environment rather than hardcoding it means
 * the credential never enters git, and changing it is a config change rather
 * than a redeploy of new code.
 */
@Component
public class BootstrapUser implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapUser.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JdbcTemplate jdbc;
    private final String username;
    private final String password;

    public BootstrapUser(UserRepository users, PasswordEncoder encoder, JdbcTemplate jdbc,
                         @Value("${outbox.admin.username:}") String username,
                         @Value("${outbox.admin.password:}") String password) {
        this.users = users;
        this.encoder = encoder;
        this.jdbc = jdbc;
        this.username = username;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.count() > 0) {
            claimOrphanRows();
            return;
        }
        if (username.isBlank() || password.isBlank()) {
            log.warn("No users exist and outbox.admin.username/password are unset. "
                   + "Set OUTBOX_ADMIN_USERNAME and OUTBOX_ADMIN_PASSWORD, then restart.");
            return;
        }
        User user = new User(username.trim(), encoder.encode(password));
        user.setDisplayName(username.trim());
        users.save(user);
        log.info("Created initial user '{}'", user.getUsername());
        claimOrphanRows();
    }

    /**
     * Assigns any pre-existing rows to the first user. Only ever matches on a
     * database created before V2 — on a fresh install it updates nothing.
     */
    private void claimOrphanRows() {
        Long first = jdbc.queryForObject("select min(id) from users", Long.class);
        if (first == null) return;
        int a = jdbc.update("update companies    set user_id = ? where user_id is null", first);
        int b = jdbc.update("update applications set user_id = ? where user_id is null", first);
        int c = jdbc.update("update contacts     set user_id = ? where user_id is null", first);
        if (a + b + c > 0) {
            log.info("Assigned {} pre-existing rows to user {}", a + b + c, first);
        }
    }
}
