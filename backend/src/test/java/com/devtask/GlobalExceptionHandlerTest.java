package com.devtask;

import com.devtask.dto.ErroResponseDTO;
import com.devtask.exception.GlobalExceptionHandler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.mock.web.MockHttpServletRequest;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void configurar() {

        handler = new GlobalExceptionHandler();

        request = new MockHttpServletRequest(
                "GET",
                "/api/tarefas"
        );
    }

    @Test
    void deveRetornarErro500() {

        ResponseEntity<ErroResponseDTO> resposta =
                handler.tratarErroInesperado(
                        new RuntimeException("Falha interna"),
                        request
                );

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                resposta.getStatusCode()
        );

        assertNotNull(resposta.getBody());
        assertEquals(500, resposta.getBody().status());

        assertEquals(
                "Erro interno do servidor",
                resposta.getBody().erro()
        );
    }

    @Test
    void naoDeveExporDetalhesInternos() {

        String informacaoSensivel =
                "SQL Server: senha=INFORMACAO_INTERNA_TESTE";

        ResponseEntity<ErroResponseDTO> resposta =
                handler.tratarErroInesperado(
                        new RuntimeException(informacaoSensivel),
                        request
                );

        assertNotNull(resposta.getBody());

        assertFalse(
                resposta.getBody().toString()
                        .contains(informacaoSensivel)
        );

        assertFalse(
                resposta.getBody().mensagem().contains("senha=")
        );
    }

    @Test
    void deveRetornarErro503QuandoBancoIndisponivel() {

        ResponseEntity<ErroResponseDTO> resposta =
                handler.tratarBancoIndisponivel(
                        new DataAccessResourceFailureException(
                                "Falha de conexao"
                        ),
                        request
                );

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                resposta.getStatusCode()
        );

        assertNotNull(resposta.getBody());
        assertEquals(503, resposta.getBody().status());

        assertEquals(
                "Serviço indisponível",
                resposta.getBody().erro()
        );
    }

    @Test
    void devePreservarErro409DeIntegridade() {

        ResponseEntity<ErroResponseDTO> resposta =
                handler.tratarIntegridade(
                        new DataIntegrityViolationException(
                                "Violacao de integridade"
                        ),
                        request
                );

        assertEquals(
                HttpStatus.CONFLICT,
                resposta.getStatusCode()
        );
    }

    @Test
    void devePreservarErro404DoSpring() {

        ResponseEntity<ErroResponseDTO> resposta =
                handler.tratarErroInesperado(
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND
                        ),
                        request
                );

        assertEquals(
                HttpStatus.NOT_FOUND,
                resposta.getStatusCode()
        );
    }

    @Test
    void devePreservarErro405DoSpring() {

        ResponseEntity<ErroResponseDTO> resposta =
                handler.tratarErroInesperado(
                        new HttpRequestMethodNotSupportedException(
                            "POST",
                            java.util.List.of("GET")
            ),
                        request
                );

        assertEquals(
                HttpStatus.METHOD_NOT_ALLOWED,
                resposta.getStatusCode()
        );

        assertTrue(
                resposta.getHeaders().getAllow()
                        .contains(org.springframework.http.HttpMethod.GET)
        );
    }

    @Test
    void devePreservarErro415DoSpring() {

        ResponseEntity<ErroResponseDTO> resposta =
                handler.tratarErroInesperado(
                        new ResponseStatusException(
                                HttpStatus.UNSUPPORTED_MEDIA_TYPE
                        ),
                        request
                );

        assertEquals(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                resposta.getStatusCode()
        );
    }

    @Test
    void devePreservarTratamentoDeAcessoNegado() {

        assertThrows(
                AccessDeniedException.class,
                () -> handler.tratarErroInesperado(
                        new AccessDeniedException("Teste"),
                        request
                )
        );
    }

    @Test
    void devePreservarTratamentoDeAutenticacao() {

        assertThrows(
                BadCredentialsException.class,
                () -> handler.tratarErroInesperado(
                        new BadCredentialsException("Teste"),
                        request
                )
        );
    }

    @Test
    void deveRetornarEstruturaPadronizadaDeErro() {

        ResponseEntity<ErroResponseDTO> resposta =
                handler.tratarErroInesperado(
                        new IllegalStateException("Teste"),
                        request
                );

        ErroResponseDTO corpo = resposta.getBody();

        assertNotNull(corpo);
        assertNotNull(corpo.timestamp());
        assertNotNull(corpo.erro());
        assertNotNull(corpo.mensagem());

        assertEquals(500, corpo.status());
        assertEquals("/api/tarefas", corpo.caminho());

        assertNotNull(corpo.campos());
        assertTrue(corpo.campos().isEmpty());
    }
}