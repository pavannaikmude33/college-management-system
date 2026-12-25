package com.pavan.college.config;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@ControllerAdvice
public class GlobalModelAdvice {
    @ModelAttribute("currentUsername")
    public String currentUsername(Authentication auth) { return auth != null ? auth.getName() : ""; }
    @ModelAttribute("navRole")
    public String navRole(Authentication auth) {
        if (auth == null) return "";
        return auth.getAuthorities().stream().findFirst()
            .map(a -> a.getAuthority().replace("ROLE_", "")).orElse("");
    }
}
