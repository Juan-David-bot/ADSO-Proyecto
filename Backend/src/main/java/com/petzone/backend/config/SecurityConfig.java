package com.petzone.backend.config;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.NullRequestCache;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.petzone.backend.security.PetZoneUserDetailsService;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final PetZoneUserDetailsService userDetailsService;

    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;

    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

            .cors(cors -> cors
                .configurationSource(corsConfigurationSource())
            )

            .csrf(csrf -> csrf.spa())

            .authenticationProvider(authenticationProvider())

            .authorizeHttpRequests(auth -> auth

                // ENDPOINTS PUBLICOS

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/csrf",
                    "/actuator/health",
                    "/api/categorias",
                    "/api/productos",
                    "/api/productos/*",
                    "/api/imagenes/productos/*",
                    "/api/imagenes/categorias/*",
                    "/api/servicios-veterinarios",
                    "/api/servicios-veterinarios/*"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/login",
                    "/api/auth/registro"
                ).permitAll()

                // AUTENTICACION

                .requestMatchers(
                    "/api/auth/me",
                    "/api/auth/logout"
                ).authenticated()

                // PERFIL DEL CLIENTE

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/auth/perfil"
                ).hasAuthority("perfil.ver")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/auth/perfil"
                ).hasAuthority("perfil.editar")

                // DIRECCIONES

                .requestMatchers(
                    "/api/direcciones",
                    "/api/direcciones/**"
                ).hasAuthority("direcciones.gestionar")

                // CARRITO

                .requestMatchers(
                    "/api/carrito",
                    "/api/carrito/**"
                ).hasAuthority("carrito.gestionar")

                // FAVORITOS

                .requestMatchers(
                    "/api/favoritos",
                    "/api/favoritos/**"
                ).hasAuthority("favoritos.gestionar")

                // PAGOS DEL CLIENTE

.requestMatchers(
    HttpMethod.GET,
    "/api/pagos",
    "/api/pagos/**"
).hasAuthority("compras.ver")

.requestMatchers(
    HttpMethod.POST,
    "/api/pagos"
).hasAuthority("compras.realizar")

// MASCOTAS DEL CLIENTE

.requestMatchers(
    "/api/mascotas",
    "/api/mascotas/**"
).hasAuthority("mascotas.propias")

// IMAGENES PRIVADAS DE MASCOTAS

.requestMatchers(
    HttpMethod.GET,
    "/api/imagenes/mascotas/*"
).authenticated()

// CITAS VETERINARIAS DEL CLIENTE

.requestMatchers(
    "/api/citas",
    "/api/citas/**"
).hasAuthority("citas.propias")

// HISTORIAL CLINICO DEL CLIENTE

.requestMatchers(
    HttpMethod.GET,
    "/api/historial-clinico",
    "/api/historial-clinico/**"
).hasAuthority("historial_clinico.propio")

                // ADMINISTRACION

                .requestMatchers(
                    "/api/admin/**"
                ).hasAuthority("dashboard.ver")

                // PEDIDOS DEL CLIENTE

.requestMatchers(
    HttpMethod.GET,
    "/api/pedidos",
    "/api/pedidos/**"
).hasAuthority("compras.ver")

.requestMatchers(
    HttpMethod.POST,
    "/api/pedidos"
).hasAuthority("compras.realizar")

                // DENEGAR ACCESOS NO AUTORIZADOS

                .anyRequest().denyAll()

            )

            .sessionManagement(session -> session

                .sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )

                .sessionFixation(fixation ->
                    fixation.changeSessionId()
                )

            )

            .requestCache(cache -> cache
                .requestCache(new NullRequestCache())
            )

            .formLogin(form -> form

                .loginProcessingUrl("/api/auth/login")

                .usernameParameter("correo")

                .passwordParameter("contrasena")

                .successHandler(
                    (request, response, authentication) -> {

                        response.setStatus(
                            HttpServletResponse.SC_OK
                        );

                        response.setContentType(
                            "application/json;charset=UTF-8"
                        );

                        response.getWriter().write(
                            "{\"mensaje\":\"Inicio de sesion exitoso\"}"
                        );

                    }
                )

                .failureHandler(
                    (request, response, exception) -> {

                        response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED
                        );

                        response.setContentType(
                            "application/json;charset=UTF-8"
                        );

                        response.getWriter().write(
                            "{\"mensaje\":\"Credenciales incorrectas o acceso no disponible\"}"
                        );

                    }
                )

            )

            .logout(logout -> logout

                .logoutUrl("/api/auth/logout")

                .invalidateHttpSession(true)

                .clearAuthentication(true)

                .deleteCookies(
                    "JSESSIONID",
                    "XSRF-TOKEN"
                )

                .logoutSuccessHandler(
                    (request, response, authentication) -> {

                        response.setStatus(
                            HttpServletResponse.SC_OK
                        );

                        response.setContentType(
                            "application/json;charset=UTF-8"
                        );

                        response.getWriter().write(
                            "{\"mensaje\":\"Sesion cerrada correctamente\"}"
                        );

                    }
                )

            )

            .exceptionHandling(exception -> exception

                .authenticationEntryPoint(
                    (request, response, error) -> {

                        response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED
                        );

                        response.setContentType(
                            "application/json;charset=UTF-8"
                        );

                        response.getWriter().write(
                            "{\"mensaje\":\"Debes iniciar sesion\"}"
                        );

                    }
                )

                .accessDeniedHandler(
                    (request, response, error) -> {

                        response.setStatus(
                            HttpServletResponse.SC_FORBIDDEN
                        );

                        response.setContentType(
                            "application/json;charset=UTF-8"
                        );

                        response.getWriter().write(
                            "{\"mensaje\":\"Acceso denegado\"}"
                        );

                    }
                )

            )

            .httpBasic(basic -> basic.disable());

        return http.build();

    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of(frontendUrl)
        );

        configuration.setAllowedMethods(
            List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
            )
        );

        configuration.setAllowedHeaders(
            List.of(
                "Content-Type",
                "X-XSRF-TOKEN",
                "X-CSRF-TOKEN",
                "Accept"
            )
        );

        configuration.setAllowCredentials(true);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
            "/**",
            configuration
        );

        return source;

    }

}