package com.gestion.proyectos.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.session.HttpSessionEventPublisher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final ClienteDetailsService    clienteDetailsService;
    private final OAuthLoginSuccessHandler oauthSuccessHandler;
    private final FormLoginSuccessHandler  formLoginSuccessHandler;

    public SecurityConfig(ClienteDetailsService clienteDetailsService,
                          OAuthLoginSuccessHandler oauthSuccessHandler,
                          FormLoginSuccessHandler formLoginSuccessHandler) {
        this.clienteDetailsService   = clienteDetailsService;
        this.oauthSuccessHandler     = oauthSuccessHandler;
        this.formLoginSuccessHandler = formLoginSuccessHandler;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    "/api/auth/registro",
                    "/api/calificaciones/**"))

            .authorizeHttpRequests(auth -> auth

                // Recursos públicos
                .requestMatchers(
                    "/api/auth/**", "/login", "/registro",
                    "/css/**", "/js/**", "/img/**",
                    "/error", "/error-page", "/acceso-denegado",
                    "/oauth2/**"
                ).permitAll()

                // Solo ADMIN puede gestionar categorías (crear/editar/eliminar)
                .requestMatchers(
                    "/categorias/guardar",
                    "/categorias/eliminar/**",
                    "/categorias/toggle/**"
                ).hasRole("ADMIN")

                // Endpoint REST de categorías (para selects en formularios)
                .requestMatchers("/categorias/api")
                    .hasAnyRole("ADMIN", "VENDEDOR", "USER", "DISTRIBUIDOR")

                // ADMIN + VENDEDOR pueden gestionar productos y proyectos
                .requestMatchers(
                    "/productos/guardar", "/productos/eliminar/**",
                    "/proyectos/guardar", "/proyectos/eliminar/**"
                ).hasAnyRole("ADMIN", "VENDEDOR")

                // Panel de administración exclusivo para ADMIN
                .requestMatchers("/admin/**")
                    .hasRole("ADMIN")

                // Seeder solo para ADMIN
                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                // Distribuidores
                .requestMatchers("/distribuidor/**")
                    .hasAnyRole("ADMIN", "DISTRIBUIDOR")

                // Pedidos completos para ADMIN/VENDEDOR
                .requestMatchers("/pedidos/todos", "/pedidos/gestionar/**")
                    .hasAnyRole("ADMIN", "VENDEDOR")

                // Rutas generales autenticadas
                .requestMatchers(
                    "/", "/productos/**", "/categorias/**",
                    "/carrito/**", "/pedidos/**", "/proyectos/**",
                    "/perfil/**"
                ).hasAnyRole("ADMIN", "USER", "VENDEDOR", "DISTRIBUIDOR")

                .anyRequest().authenticated()
            )

            .userDetailsService(clienteDetailsService)

            // ── Login con formulario ───────────────────────────────────────
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(formLoginSuccessHandler)
                .failureUrl("/login?error=true")
                .permitAll())

            // ── Login con OAuth2 (Google / GitHub) ────────────────────────
            .oauth2Login(oauth -> oauth
                .loginPage("/login")
                .successHandler(oauthSuccessHandler)
                .failureUrl("/login?error=oauth"))

            .sessionManagement(sess -> sess
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .invalidSessionUrl("/login?sesionExpirada=true")
                .maximumSessions(1)
                .expiredUrl("/login?sesionExpirada=true"))

            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acceso-denegado"))

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .clearAuthentication(true)
                .permitAll());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }
}
