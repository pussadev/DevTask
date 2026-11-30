package com.devtask.exception;

import com.devtask.dto.ErroResponseDTO;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;

import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarRecursoNaoEncontrado(
            RecursoNaoEncontradoException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                ex.getMessage(),
                request,
                Map.of()
        );
    }

    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponseDTO> tratarConflito(
            ConflitoException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.CONFLICT,
                "Conflito de dados",
                ex.getMessage(),
                request,
                Map.of()
        );
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroResponseDTO> tratarCredenciaisInvalidas(
            CredenciaisInvalidasException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.UNAUTHORIZED,
                "Não autorizado",
                "E-mail ou senha inválidos",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponseDTO> tratarRegraNegocio(
            RegraNegocioException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Regra de negócio violada",
                ex.getMessage(),
                request,
                Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> tratarValidacao(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        Map<String, String> campos = new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(erro -> campos.putIfAbsent(
                        erro.getField(),
                        erro.getDefaultMessage() != null
                                ? erro.getDefaultMessage()
                                : "Valor inválido"
                ));

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Erro de validação",
                "Existem campos inválidos na requisição",
                request,
                campos
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> tratarJsonInvalido(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                "O corpo da requisição está ausente ou possui dados inválidos",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponseDTO> tratarParametroInvalido(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Parâmetro inválido",
                "Um parâmetro da requisição possui formato inválido",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponseDTO> tratarIntegridade(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {

        return criarResposta(
                HttpStatus.CONFLICT,
                "Conflito de integridade",
                "A operação viola uma restrição de integridade dos dados",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ErroResponseDTO> tratarBancoIndisponivel(
            DataAccessResourceFailureException ex,
            HttpServletRequest request
    ) {

        logger.error(
                "Falha de acesso ao banco de dados. Metodo: {}. Tipo: {}",
                request.getMethod(),
                ex.getClass().getSimpleName()
        );

        return criarResposta(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Serviço indisponível",
                "O serviço está temporariamente indisponível. Tente novamente mais tarde.",
                request,
                Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponseDTO> tratarErroInesperado(
            Exception ex,
            HttpServletRequest request
    ) {

        // Preserva o tratamento de seguranca existente.
        if (ex instanceof AccessDeniedException acessoNegado) {
            throw acessoNegado;
        }

        if (ex instanceof AuthenticationException autenticacao) {
            throw autenticacao;
        }

        // Preserva os codigos HTTP das excecoes nativas do Spring.
        if (ex instanceof ErrorResponse erroSpring) {

            HttpStatusCode status = erroSpring.getStatusCode();

            HttpStatus statusConhecido =
                    HttpStatus.resolve(status.value());

            String titulo = statusConhecido != null
                    ? statusConhecido.getReasonPhrase()
                    : "Erro HTTP";

            String mensagem = status.is5xxServerError()
                    ? "Não foi possível processar a operação."
                    : "A requisição não pôde ser processada.";

            if (status.is5xxServerError()) {

                logger.error(
                        "Erro HTTP {}. Metodo: {}. Tipo: {}",
                        status.value(),
                        request.getMethod(),
                        ex.getClass().getSimpleName()
                );
            }

            return ResponseEntity
                    .status(status)
                    .headers(erroSpring.getHeaders())
                    .body(new ErroResponseDTO(
                            LocalDateTime.now(),
                            status.value(),
                            titulo,
                            mensagem,
                            request.getRequestURI(),
                            Map.of()
                    ));
        }

        logger.error(
                "Erro interno inesperado. Metodo: {}. Tipo: {}",
                request.getMethod(),
                ex.getClass().getSimpleName()
        );

        return criarResposta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno do servidor",
                "Ocorreu um erro inesperado. Tente novamente mais tarde.",
                request,
                Map.of()
        );
    }

    private ResponseEntity<ErroResponseDTO> criarResposta(
            HttpStatus status,
            String erro,
            String mensagem,
            HttpServletRequest request,
            Map<String, String> campos
    ) {

        ErroResponseDTO resposta = new ErroResponseDTO(
                LocalDateTime.now(),
                status.value(),
                erro,
                mensagem,
                request.getRequestURI(),
                campos
        );

        return ResponseEntity
                .status(status)
                .body(resposta);
    }
}