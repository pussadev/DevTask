
package com.devtask.config;

import com.devtask.repository.UsuarioRepository;
import com.devtask.security.JwtAuthenticationFilter;
import com.devtask.security.JwtService;
import com.devtask.security.SecurityErrorHandler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final SecurityErrorHandler securityErrorHandler;

    public SecurityConfig(
            JwtService jwtService,
            UsuarioRepository usuarioRepository,
            SecurityErrorHandler securityErrorHandler
    ) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.securityErrorHandler = securityErrorHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(
                        jwtService,
                        usuarioRepository
                );

        http
                .cors(Customizer.withDefaults())

                .csrf(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .requestCache(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                securityErrorHandler
                        )

                        .accessDeniedHandler(
                                securityErrorHandler
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/usuarios",
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/categorias",
                                "/api/categorias/**",
                                "/api/tecnologias",
                                "/api/tecnologias/**"
                        ).authenticated()

                        .requestMatchers(
                                "/api/categorias",
                                "/api/categorias/**",
                                "/api/tecnologias",
                                "/api/tecnologias/**"
                        ).denyAll()

                        .requestMatchers(
                                "/api/metas",
                                "/api/metas/**",
                                "/api/tarefas",
                                "/api/tarefas/**"
                        ).authenticated()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/usuarios/me"
                        ).authenticated()

                        .anyRequest().denyAll()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
