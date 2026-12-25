package com.pavan.college.controller;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class HomeController {
    @GetMapping("/") public String home(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) return "redirect:/login";
        String role = auth.getAuthorities().iterator().next().getAuthority();
        return switch (role) {
            case "ROLE_ADMIN" -> "redirect:/admin/dashboard";
            case "ROLE_FACULTY" -> "redirect:/faculty/dashboard";
            default -> "redirect:/student/dashboard";
        };
    }
    @GetMapping("/login") public String login() { return "login"; }
    @GetMapping("/access-denied") public String accessDenied() { return "access-denied"; }
}
