package ap.periskal.backend.configuration;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;

import ap.periskal.backend.security.JwtAuthenticationFilter;
import ap.periskal.backend.service.JwtService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    private static final String ROLE_ADMINISTRATOR = "Administrator";
    private static final String ROLE_SUPPORT = "Support";
    private static final String ROLE_USER = "USER";
    private static final String ROLE_FLEETMANAGER = "Fleetmanager";
    private static final String ROLE_SKIPPER = "Skipper";

    private final JwtService jwtService;

    public WebSecurityConfig(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtService);

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/exam/generate").permitAll()
                        .requestMatchers("/training/create-training")
                        .hasAnyRole(ROLE_ADMINISTRATOR, ROLE_SUPPORT)
                        .requestMatchers("/training/edit-training")
                        .hasAnyRole(ROLE_ADMINISTRATOR, ROLE_SUPPORT)
                        .requestMatchers("/module/create-module")
                        .hasAnyRole(ROLE_ADMINISTRATOR, ROLE_SUPPORT)
                        .requestMatchers("/module/edit-module")
                        .hasAnyRole(ROLE_ADMINISTRATOR, ROLE_SUPPORT)
                        .requestMatchers("/component/create-component")
                        .hasAnyRole(ROLE_ADMINISTRATOR, ROLE_SUPPORT)
                        .requestMatchers("/component/edit-component")
                        .hasAnyRole(ROLE_ADMINISTRATOR, ROLE_SUPPORT)
                        .requestMatchers("/faq")
                        .hasAnyRole(ROLE_FLEETMANAGER, ROLE_ADMINISTRATOR, ROLE_SUPPORT, ROLE_SKIPPER)
                        .requestMatchers("/help")
                        .hasAnyRole(ROLE_FLEETMANAGER, ROLE_ADMINISTRATOR, ROLE_SUPPORT, ROLE_SKIPPER)
                        .requestMatchers("/component/*/video")
                        .hasAnyRole(ROLE_FLEETMANAGER, ROLE_ADMINISTRATOR, ROLE_SUPPORT, ROLE_SKIPPER)
                        .requestMatchers("/user/**").hasRole(ROLE_USER)
                        .requestMatchers("/fleet/**")
                        .hasAnyRole(ROLE_FLEETMANAGER, ROLE_ADMINISTRATOR, ROLE_SUPPORT, ROLE_SKIPPER)
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        log.info(
                "Security filter chain configured with endpoints: /auth/** public, restricted access for /training, /module, /component, /user, /fleet");
        return http.build();
    }

    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        org.springframework.web.cors.CorsConfiguration config = new org.springframework.web.cors.CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200", "https://periskal.groups.id"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Content-Type", "Accept-Language", "Authorization", "Range", "If-Range"));
        config.setExposedHeaders(List.of("Content-Range", "Content-Length", "Accept-Ranges"));
        config.setAllowCredentials(true);
        log.info("CORS configured for allowed origins: {}", config.getAllowedOrigins());

        org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                .build();
    }

}
