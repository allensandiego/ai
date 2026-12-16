package com.allensandiego.ai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.allensandiego.ai.form.RegisterForm;
import com.allensandiego.ai.service.RegistrationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/authentication")
@RequiredArgsConstructor
public class AuthenticationController {

    private final RegistrationService registrationService;

    @GetMapping("/login")
    public String login() {
        return "authentication/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegisterForm());
        }
        return "authentication/register";
    }

    @PostMapping("/register")
    public String postRegister(@Valid @ModelAttribute("form") RegisterForm form, BindingResult bindingResult) {
        if (registrationService.existsByUsername(form.getUsername())) {
            bindingResult.rejectValue("username", "duplicate", "Username is already taken");
        }
        if (bindingResult.hasErrors()) {
            return "authentication/register";
        }
        registrationService.registerCandidate(form.getUsername().trim(), form.getPassword());
        return "redirect:/authentication/login";
    }

}