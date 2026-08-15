package com.newsportal.news_portal.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(
                            "/",
                            "/*.html",
                            "/*.js",
                            "/*.css",
                            "/login",
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs/**"
                    ).permitAll();

                    auth.requestMatchers(HttpMethod.GET, "/news/**").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/categories/**").permitAll();

                    auth.requestMatchers(HttpMethod.POST, "/users/**").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/users/me").authenticated();

                    auth.requestMatchers(HttpMethod.POST, "/news/**")
                            .hasAnyRole("AUTHOR", "ADMIN");

                    auth.requestMatchers(HttpMethod.PUT, "/news/**")
                            .hasAnyRole("AUTHOR", "ADMIN");

                    auth.requestMatchers(HttpMethod.DELETE, "/news/**")
                            .hasAnyRole("AUTHOR", "ADMIN");

                    auth.requestMatchers(HttpMethod.POST, "/categories/**")
                            .hasRole("ADMIN");

                    auth.requestMatchers(HttpMethod.PUT, "/categories/**")
                            .hasRole("ADMIN");

                    auth.requestMatchers(HttpMethod.DELETE, "/categories/**")
                            .hasRole("ADMIN");

                    auth.requestMatchers(HttpMethod.PUT, "/users/*/role")
                            .hasRole("ADMIN");

                    auth.anyRequest().authenticated();
                })

                .formLogin(form -> form
                        .loginPage("/login.html")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login.html?error=true")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login.html?logout=true")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}