
package com.devtask;

import com.devtask.dto.*;
import com.devtask.model.StatusTarefa;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DTOValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void configurar() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void finalizar() {
        factory.close();
    }

    @Test
    void deveAceitarUsuarioValido() {
        var dto = new UsuarioRequestDTO(
                "Ana",
                "ana@example.test",
                "Senha@123"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarUsuarioInvalido() {
        var dto = new UsuarioRequestDTO(
                "",
                "email-invalido",
                "123"
        );

        var erros = validator.validate(dto);

        assertEquals(3, erros.size());
    }

    @Test
    void deveAceitarLoginValido() {
        var dto = new LoginRequestDTO(
                "ana@example.test",
                "Senha@123"
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarLoginInvalido() {
        var dto = new LoginRequestDTO(
                "email-invalido",
                ""
        );

        assertEquals(2, validator.validate(dto).size());
    }

    @Test
    void deveAceitarCategoriaValida() {
        var dto = new CategoriaRequestDTO("Backend");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarCategoriaInvalida() {
        var dto = new CategoriaRequestDTO("");

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarTecnologiaValida() {
        var dto = new TecnologiaRequestDTO("Java");

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarTecnologiaInvalida() {
        var dto = new TecnologiaRequestDTO("A".repeat(81));

        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarMetaValida() {
        var dto = new MetaRequestDTO(
                "Criar API REST",
                1,
                LocalDate.of(2027, 1, 30),
                (short) 3,
                List.of(1, 2, 3)
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarMetaInvalida() {
        var dto = new MetaRequestDTO(
                "",
                -1,
                null,
                (short) 5,
                List.of(-1)
        );

        assertEquals(5, validator.validate(dto).size());
    }

    @Test
    void deveAceitarMetaSemTecnologias() {
        var dto = new MetaRequestDTO(
                "Estudar algoritmos",
                1,
                LocalDate.of(2027, 2, 10),
                (short) 2,
                List.of()
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveAceitarTarefaValida() {
        var dto = new TarefaRequestDTO(
                "Criar endpoints",
                LocalDate.of(2027, 1, 20),
                StatusTarefa.PENDENTE,
                0
        );

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void deveRejeitarTarefaInvalida() {
        var dto = new TarefaRequestDTO(
                "",
                null,
                null,
                -10
        );

        assertEquals(4, validator.validate(dto).size());
    }
}
