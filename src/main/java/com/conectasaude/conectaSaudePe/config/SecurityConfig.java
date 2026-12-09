package com.conectasaude.conectaSaudePe.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.time.Instant;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Rotas públicas: login/sessão e cadastros iniciais
                        .requestMatchers("/auth", "/auth/**", "/admin/auth").permitAll()
                        .requestMatchers(HttpMethod.POST, "/paciente", "/admin").permitAll()

                        // Rotas exclusivas de Administrador (ROLE_ADMIN)
                        .requestMatchers(HttpMethod.GET, "/admin").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/hospital", "/medico").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/hospital/**", "/medico/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/hospital/desativar/**", "/medico/desativar/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/paciente/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/consulta").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                escreverErroJson(
                                        response,
                                        HttpStatus.UNAUTHORIZED,
                                        request.getRequestURI(),
                                        "Sessão não ativa ou não autenticada. Faça login antes de acessar este recurso."
                                )
                        )
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                escreverErroJson(
                                        response,
                                        HttpStatus.FORBIDDEN,
                                        request.getRequestURI(),
                                        "Acesso negado: você não tem permissão para executar esta operação."
                                )
                        )
                );
        return http.build();
    }

    private void escreverErroJson(
            HttpServletResponse response,
            HttpStatus status,
            String path,
            String mensagem
    ) throws IOException {
        String json = """
                {
                  "status": %d,
                  "path": "%s",
                  "timestamp": "%s",
                  "message": "%s",
                  "errors": []
                }
                """.formatted(
                status.value(),
                escaparJson(path),
                Instant.now().toString(),
                escaparJson(mensagem)
        );

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

    private String escaparJson(String texto) {
        if (texto == null) {
            return "";
        }
        return texto
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}