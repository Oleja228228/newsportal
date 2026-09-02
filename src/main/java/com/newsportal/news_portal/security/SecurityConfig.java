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
                    auth.requestMatchers("/pages/admin/admin.html")
                            .hasRole("ADMIN");

                    auth.requestMatchers(
                            "/",
                            "/index.html",
                            "/pages/**",
                            "/shared/**",
                            "/login",
                            "/swagger-ui.html",
                            "/swagger-ui/**",
                            "/v3/api-docs/**"
                    ).permitAll();

                    auth.requestMatchers(HttpMethod.GET, "/news/**").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/categories/**").permitAll();

                    auth.requestMatchers(HttpMethod.POST, "/users/**").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/users/me").authenticated();
                    auth.requestMatchers(HttpMethod.GET, "/users").hasRole("ADMIN");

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
                        .loginPage("/pages/login/login.html")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/pages/login/login.html?error=true")
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/pages/login/login.html?logout=true")
                        .permitAll()
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/pages/error/403.html"));



        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}