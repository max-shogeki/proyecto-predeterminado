package pe.edu.iesptecnojuliaca.animeworld.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuracion)
            throws Exception {
        return configuracion.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   SecurityContextRepository securityContextRepository)
            throws Exception {
        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setCookiePath("/");

        RequestMatcher api = request -> request.getRequestURI().startsWith("/api/");

        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfRepository)
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        .ignoringRequestMatchers("/h2-console/**"))
                .securityContext(contexto -> contexto
                        .securityContextRepository(securityContextRepository))
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers("/", "/index.html", "/explorar.html", "/anime.html",
                                "/ayuda.html", "/login.html", "/registro.html",
                                "/css/**", "/js/**", "/img/**", "/favicon.ico", "/error").permitAll()
                        .requestMatchers("/api/auth/perfil").authenticated()
                        .requestMatchers("/api/auth/**", "/api/animes/**", "/api/generos/**",
                                "/api/jikan/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/resenas/anime/**", "/api/resenas/recientes").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/api/admin/**", "/admin.html").hasRole("ADMIN")
                        .requestMatchers("/api/**", "/mi-lista.html", "/favoritos.html", "/perfil.html").authenticated()
                        .anyRequest().permitAll())
                .exceptionHandling(errores -> errores
                        .defaultAuthenticationEntryPointFor((request, response, ex) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write(
                                    "{\"mensaje\":\"Debes iniciar sesión para continuar\"}");
                        }, api)
                        .defaultAuthenticationEntryPointFor((request, response, ex) ->
                                response.sendRedirect(request.getContextPath() + "/login.html"), request -> !api.matches(request))
                        .accessDeniedHandler((request, response, ex) -> {
                            if (api.matches(request)) {
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                                response.getWriter().write(
                                        "{\"mensaje\":\"No tienes permisos para realizar esta acción\"}");
                            } else {
                                response.sendRedirect(request.getContextPath() + "/index.html");
                            }
                        }))
                .headers(cabeceras -> cabeceras
                        .frameOptions(frame -> frame.sameOrigin()))
                .logout(logout -> logout.disable())
                .formLogin(formulario -> formulario.disable())
                .httpBasic(basico -> basico.disable())
                .sessionManagement(sesion -> sesion
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED));

        return http.build();
    }
}
