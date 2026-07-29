package com.outbox.user;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    /**
     * SecurityConfig's .loginPage("/login") only tells Spring where to send
     * unauthenticated users — it does not create the page. Without this
     * mapping the request 404s, forwards to /error, and loops.
     */
    @GetMapping("/login")
    String login() {
        return "login";
    }
}
