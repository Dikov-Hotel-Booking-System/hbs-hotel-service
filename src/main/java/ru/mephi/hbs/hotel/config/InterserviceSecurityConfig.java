package ru.mephi.hbs.hotel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import static org.springframework.http.HttpMethod.POST;
import static org.springframework.security.config.Customizer.withDefaults;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;
import static ru.mephi.hbs.hotel.controller.RoomController.RELEASE_ROOM;

@Configuration
public class InterserviceSecurityConfig {

    private static final String BOOKING_SERVICE = "hbs-booking-service";
    private static final String BOOKING_AUTHORITY = "BOOKING_SERVICE";

    @Bean
    @Order(1)
    SecurityFilterChain interserviceSecurityFilterChain(
            HttpSecurity http,
            @Value("${hbs.interservice.password:}") String password
    ) {
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        InMemoryUserDetailsManager accounts = new InMemoryUserDetailsManager();
        if (!password.isBlank()) {
            accounts.createUser(User.withUsername(BOOKING_SERVICE)
                    .password(passwordEncoder.encode(password))
                    .authorities(BOOKING_AUTHORITY)
                    .build());
        }

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(accounts);
        provider.setPasswordEncoder(passwordEncoder);

        return http.securityMatcher(PathPatternRequestMatcher.withDefaults().matcher(POST, RELEASE_ROOM))
                .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
                .csrf(AbstractHttpConfigurer::disable)
                .authenticationProvider(provider)
                .authorizeHttpRequests(authorize -> authorize.anyRequest().hasAuthority(BOOKING_AUTHORITY))
                .httpBasic(withDefaults())
                .build();
    }

}
