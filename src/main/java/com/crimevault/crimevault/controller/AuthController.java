package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.User;
import com.crimevault.crimevault.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Login page
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // Signup page
    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    // Handle signup
    @PostMapping("/signup")
    public String signup(@ModelAttribute User user, Model model) {
        // Check if email already exists
        Optional<User> existingUser = userRepo.findByEmail(user.getEmail());
        if (existingUser.isPresent()) {
            model.addAttribute("error", "Email already exists. Please use a different email.");
            model.addAttribute("user", user);
            return "signup";
        }

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        userRepo.save(user);
        model.addAttribute("success", "Signup successful. Please login!");
        return "redirect:/login?signup=success";
    }
}
