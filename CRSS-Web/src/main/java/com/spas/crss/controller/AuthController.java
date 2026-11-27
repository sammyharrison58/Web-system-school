package com.spas.crss.controller;

import com.spas.crss.model.User;
import com.spas.crss.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    private final UserRepository userRepo;

    public AuthController(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        User user = userRepo.findByUsername(auth.getName()).orElseThrow();
        return switch (user.getRole()) {
            case STUDENT -> "redirect:/student/dashboard";
            case LECTURER -> "redirect:/lecturer/dashboard";
            case COD -> "redirect:/cod/dashboard";
            case TIMETABLER -> "redirect:/timetabler/dashboard";
        };
    }
}
