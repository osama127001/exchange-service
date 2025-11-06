package com.sumerge.currency.config;

import com.sumerge.currency.filter.CorrelationIdFilter;
import com.sumerge.currency.filter.RateLimitFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.user.name1}")
    private String user1;

    @Value("${app.user.name2}")
    private String user2;

    @Value("${app.user.password}")
    private String password;

    @Bean
    public UserDetailsService userDetailsService() {
        var user = User.withUsername(user1)
                .password(password)
                .roles("ADMIN")
                .build();
        var admin = User.withUsername(user2)
                .password(password)
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           RateLimitFilter rateLimitFilter,
                                           CorrelationIdFilter correlationIdFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                )
                .addFilterBefore(correlationIdFilter, BasicAuthenticationFilter.class)
                .addFilterAfter(rateLimitFilter, BasicAuthenticationFilter.class)
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
