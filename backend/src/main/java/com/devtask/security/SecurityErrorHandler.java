
package com.devtask.security;

import com.devtask.dto.ErroResponseDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

@Component
public class SecurityErrorHandler implements
        AuthenticationEntryPoint,
        AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    public SecurityErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {

        response.setHeader("WWW-Authenticate", "Bearer");

        escreverResposta(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "Não autorizado",
                "Autenticação necessária ou token inválido"
        );
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception
    ) throws IOException {

        escreverResposta(
                request,
                response,
                HttpStatus.FORBIDDEN,
                "Acesso negado",
                "Você não possui permissão para acessar este recurso"
        );
    }

    private void escreverResposta(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String erro,
            String mensagem
    ) throws IOException {

        ErroResponseDTO resposta = new ErroResponseDTO(
                LocalDateTime.now(),
                status.value(),
                erro,
                mensagem,
                request.getRequestURI(),
                Map.of()
        );

        response.setStatus(status.value());

        response.setContentType(
                MediaType.APPLICATION_JSON_VALUE
        );

        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        response.getWriter().write(
                objectMapper.writeValueAsString(resposta)
        );
    }
}
