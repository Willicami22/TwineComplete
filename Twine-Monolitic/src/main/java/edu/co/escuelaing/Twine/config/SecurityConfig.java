package edu.co.escuelaing.Twine.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.Set;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${AUTH0_ISSUER_URI}")
    private String issuerUri;

    @Value("${AUTH0_JWK_SET_URI}")
    private String jwkSetUri;

    @Value("${AUTH0_AUDIENCE}")
    private String audience;

    // Public paths where JWT validation should be skipped entirely
    private static final Set<String> PUBLIC_PATHS = Set.of("/api/stream");
    private static final String PUBLIC_POSTS_PREFIX = "/api/posts/";
    private static final String SWAGGER_UI_PREFIX = "/swagger-ui";
    private static final String API_DOCS_PREFIX = "/v3/api-docs";

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();

        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(issuerUri);
        OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<List<String>>(
            "aud", aud -> aud != null && aud.contains(audience)
        );
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));
        return decoder;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        DefaultBearerTokenResolver baseResolver = new DefaultBearerTokenResolver();

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/stream").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/posts/*").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                // Skip JWT extraction entirely for public GET endpoints so a
                // network failure reaching Auth0 does not crash the request.
                .bearerTokenResolver(request -> {
                    String method = request.getMethod();
                    String path = request.getServletPath();
                    boolean isSwagger = path.startsWith(SWAGGER_UI_PREFIX)
                        || path.startsWith(API_DOCS_PREFIX)
                        || "/swagger-ui.html".equals(path);
                    boolean isPublicGet = "GET".equalsIgnoreCase(method)
                        && (PUBLIC_PATHS.contains(path)
                            || (path.startsWith(PUBLIC_POSTS_PREFIX)
                                && !path.substring(PUBLIC_POSTS_PREFIX.length()).contains("/")));
                    return (isSwagger || isPublicGet) ? null : baseResolver.resolve(request);
                })
                .jwt(jwt -> jwt.decoder(jwtDecoder()))
                // Return 401 instead of 500 when Auth0 is unreachable
                .authenticationEntryPoint((request, response, ex) ->
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
            );

        return http.build();
    }
}
