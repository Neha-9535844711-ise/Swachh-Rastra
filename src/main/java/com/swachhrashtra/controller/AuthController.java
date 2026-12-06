package com.swachhrashtra.controller;

import com.swachhrashtra.dto.RegisterRequest;
import com.swachhrashtra.service.UserService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;


    // =========================
    // HOME PAGE
    // =========================

    @GetMapping("/")
    public String home() {
        return "home";
    }


    // =========================
    // LOGIN PAGE
    // =========================

    @GetMapping("/login")
    public String login() {
        return "login";
    }


    // =========================
    // REGISTER PAGE
    // =========================

    @GetMapping("/register")
    public String register(Model model) {

        model.addAttribute("registerRequest", new RegisterRequest());

        return "register";
    }


    // =========================
    // REGISTER USER
    // =========================

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {

            userService.registerCitizen(request);

            model.addAttribute(
                    "success",
                    "Registration successful. Please login."
            );

            return "login";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            return "register";
        }
    }
}