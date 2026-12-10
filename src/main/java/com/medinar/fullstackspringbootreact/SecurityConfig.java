package com.medinar.fullstackspringbootreact;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

@Configuration
public class SecurityConfig {

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider authenticationProvider
    ) throws Exception {
        http
                .authenticationProvider(authenticationProvider)
                .authorizeRequests()
                    .antMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                    .antMatchers(HttpMethod.POST, "/api/v1/auth/register").permitAll()
                    .anyRequest().authenticated()
                .and()
                .csrf()
                    .csrfTokenRepository(
                            CookieCsrfTokenRepository.withHttpOnlyFalse()
                    )
                .and()
                .formLogin()
                    .loginProcessingUrl("/api/v1/auth/login")
                    .successHandler((request, response, authentication) -> {
                        if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
                            response.setStatus(204);
                        } else {
                            response.sendRedirect("/");
                        }
                    })
                    .failureHandler((request, response, exception) ->
                            response.sendError(401)
                    )
                .and()
                .logout()
                    .logoutUrl("/api/v1/auth/logout")
                    .invalidateHttpSession(true)
                    .clearAuthentication(true)
                    .logoutSuccessHandler((request, response, authentication) ->
                            response.setStatus(204)
                    );

        return http.build();
    }
}
