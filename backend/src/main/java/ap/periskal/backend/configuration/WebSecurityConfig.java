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
                                                .hasAnyRole("Administrator", "Support")
                                                .requestMatchers("/training/edit-training")
                                                .hasAnyRole("Administrator", "Support")
                                                .requestMatchers("/module/create-module")
                                                .hasAnyRole("Administrator", "Support")
                                                .requestMatchers("/module/edit-module")
                                                .hasAnyRole("Administrator", "Support")
                                                .requestMatchers("/component/create-component")
                                                .hasAnyRole("Administrator", "Support")
                                                .requestMatchers("/component/edit-component")
                                                .hasAnyRole("Administrator", "Support")
                                                .requestMatchers("/user/**").hasRole("USER")
                                                .requestMatchers("/fleet/**")
                                                .hasAnyRole("Fleetmanager", "Administrator", "Support", "Skipper")
                                                .anyRequest().authenticated())
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS));
                log.info("Security filter chain configured with endpoints: /auth/** public, restricted access for /training, /module, /component, /user, /fleet");
                return http.build();
        }

        @Bean
        public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
                org.springframework.web.cors.CorsConfiguration config = new org.springframework.web.cors.CorsConfiguration();
                config.setAllowedOrigins(List.of("http://localhost:4200", "https://periskal.groups.id"));
                config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
                config.setAllowedHeaders(List.of("Content-Type", "Accept-Language"));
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
