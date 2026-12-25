package com.pavan.college.config;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
          .authorizeHttpRequests(auth -> auth
            .requestMatchers("/", "/login", "/css/**", "/js/**", "/error").permitAll()
            .requestMatchers("/h2-console/**").permitAll()
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/faculty/**").hasRole("FACULTY")
            .requestMatchers("/student/**").hasRole("STUDENT")
            .requestMatchers("/api/students/**").hasAnyRole("ADMIN", "FACULTY")
            .requestMatchers("/api/**").authenticated()
            .anyRequest().authenticated())
          .formLogin(form -> form.loginPage("/login").permitAll()
            .successHandler((req, res, auth) -> {
                String role = auth.getAuthorities().iterator().next().getAuthority();
                String target = switch (role) {
                    case "ROLE_ADMIN" -> "/admin/dashboard";
                    case "ROLE_FACULTY" -> "/faculty/dashboard";
                    default -> "/student/dashboard";
                };
                res.sendRedirect(req.getContextPath() + target);
            }))
          .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout").permitAll())
          .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"))
          .headers(h -> h.frameOptions(f -> f.sameOrigin())); // H2 console in dev only
        return http.build();
    }
}
