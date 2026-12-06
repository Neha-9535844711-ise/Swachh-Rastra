package com.swachhrashtra.config;

import com.swachhrashtra.security.CustomerUserDetailsService;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomerUserDetailsService userDetailsService;


    // =========================================================
    // PASSWORD ENCODER
    // =========================================================

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();

    }


    // =========================================================
    // AUTHENTICATION PROVIDER
    // =========================================================

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }


    // =========================================================
    // SECURITY FILTER CHAIN
    // =========================================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http


            // -------------------------------------------------
            // CSRF
            // -------------------------------------------------

            .csrf(csrf -> csrf
                    .ignoringRequestMatchers("/api/**")
            )


            // -------------------------------------------------
            // AUTHORIZATION
            // -------------------------------------------------

            .authorizeHttpRequests(auth -> auth

                    // PUBLIC PAGES

                    .requestMatchers(
                            "/",
                            "/register",
                            "/login",
                            "/error"
                    ).permitAll()


                    // PUBLIC STATIC FILES

                    .requestMatchers(
                            "/css/**",
                            "/js/**",
                            "/images/**",
                            "/uploads/**"
                    ).permitAll()


                    // ADMIN PAGES

                    .requestMatchers("/admin/**")
                    .hasRole("ADMIN")


                    // CITIZEN PAGES

                    .requestMatchers("/citizen/**")
                    .hasRole("CITIZEN")


                    // REPORT APIs

                    .requestMatchers("/api/reports/**")
                    .authenticated()


                    // VEHICLE APIs

                    .requestMatchers("/api/vehicle/**")
                    .authenticated()


                    // ASSISTANT API

                    .requestMatchers("/api/assistant/**")
                    .authenticated()


                    // EVERYTHING ELSE

                    .anyRequest()
                    .authenticated()
            )


            // -------------------------------------------------
            // LOGIN
            // -------------------------------------------------

            .formLogin(form -> form

                    .loginPage("/login")

                    .loginProcessingUrl("/login")

                    .usernameParameter("email")

                    .passwordParameter("password")


                    .successHandler(
                            (request, response, authentication) -> {

                                boolean isAdmin =
                                        authentication
                                                .getAuthorities()
                                                .stream()
                                                .anyMatch(
                                                        a -> a.getAuthority()
                                                                .equals("ROLE_ADMIN")
                                                );


                                if (isAdmin) {

                                    response.sendRedirect(
                                            "/admin/dashboard"
                                    );

                                } else {

                                    response.sendRedirect(
                                            "/citizen/dashboard"
                                    );

                                }

                            }
                    )


                    .failureUrl("/login?error=true")

                    .permitAll()
            )


            // -------------------------------------------------
            // LOGOUT
            // -------------------------------------------------

            .logout(logout -> logout

                    .logoutUrl("/logout")

                    .logoutSuccessUrl("/login?logout=true")

                    .permitAll()
            )


            // -------------------------------------------------
            // ACCESS DENIED
            // -------------------------------------------------

            .exceptionHandling(ex ->
                    ex.accessDeniedPage("/error")
            )


            // -------------------------------------------------
            // AUTHENTICATION PROVIDER
            // -------------------------------------------------

            .authenticationProvider(
                    authenticationProvider()
            );


        return http.build();
    }

}