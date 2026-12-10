package ru.mephi.hbs.hotel.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtAudienceValidator;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import ru.mephi.hbs.hotel.controller.HotelController;
import ru.mephi.hbs.hotel.controller.RoomController;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;

import static jakarta.servlet.DispatcherType.ERROR;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;
import static ru.mephi.hbs.hotel.config.OpenApiConfig.SWAGGER_UI_ALL;
import static ru.mephi.hbs.hotel.config.OpenApiConfig.SWAGGER_UI_HTML;
import static ru.mephi.hbs.hotel.config.OpenApiConfig.V3_API_DOCS;
import static ru.mephi.hbs.hotel.config.OpenApiConfig.V3_API_DOCS_ALL;
import static ru.mephi.hbs.hotel.config.OpenApiConfig.V3_API_DOCS_YAML;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName("role");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return http.sessionManagement(session -> session
                        .sessionCreationPolicy(STATELESS)
                )
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        PathPatternRequestMatcher.withDefaults().matcher(POST, HotelController.BASE),
                        PathPatternRequestMatcher.withDefaults().matcher(POST, RoomController.BASE),
                        PathPatternRequestMatcher.withDefaults().matcher(DELETE, HotelController.BASE),
                        PathPatternRequestMatcher.withDefaults().matcher(DELETE, RoomController.BASE)
                ))
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(ERROR)
                        .permitAll()
                        .requestMatchers(
                                GET,
                                V3_API_DOCS,
                                V3_API_DOCS_ALL,
                                V3_API_DOCS_YAML,
                                SWAGGER_UI_HTML,
                                SWAGGER_UI_ALL
                        )
                        .permitAll()
                        .requestMatchers(
                                GET,
                                HotelController.BASE,
                                RoomController.BASE,
                                RoomController.GET_RECOMMENDED_ROOMS
                        )
                        .hasRole("USER")
                        .requestMatchers(GET, RoomController.GET_ROOM_STATISTICS)
                        .authenticated()
                        .requestMatchers(
                                POST,
                                HotelController.BASE,
                                RoomController.BASE
                        )
                        .authenticated()
                        .requestMatchers(
                                DELETE,
                                HotelController.BASE,
                                RoomController.BASE
                        )
                        .authenticated()
                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(authenticationConverter)
                        )
                )
                .build();
    }

    @Bean
    JwtDecoder jwtDecoder(
            @Value("${spring.security.oauth2.resourceserver.jwt.public-key-location:#{null}}")
            Resource publicKey
    ) throws IOException {
        if (publicKey == null) {
            throw new IllegalStateException(
                    "Укажите путь к открытому ключу JWT в spring.security.oauth2.resourceserver.jwt.public-key-location"
            );
        }

        RSAPublicKey rsaPublicKey;
        try (InputStream input = publicKey.getInputStream()) {
            rsaPublicKey = RsaKeyConverters.x509().convert(input);
        }

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(rsaPublicKey).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("hbs-booking-service"),
                new JwtAudienceValidator("hbs-api"),
                new JwtClaimValidator<Instant>(JwtClaimNames.EXP, obj -> true)
        ));
        return decoder;
    }
}
