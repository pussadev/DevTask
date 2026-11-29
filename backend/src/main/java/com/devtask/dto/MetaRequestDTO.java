
package com.devtask.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record MetaRequestDTO(

    @NotBlank(message = "O título é obrigatório")
    @Size(max = 120,
          message = "O título deve ter até 120 caracteres")
    String titulo,

    @NotNull(message = "A categoria é obrigatória")
    @Positive(message = "O ID da categoria deve ser positivo")
    Integer categoriaId,

    @NotNull(message = "O prazo é obrigatório")
    LocalDate prazo,

    @NotNull(message = "A prioridade é obrigatória")
    @Min(value = 1, message = "A prioridade mínima é 1")
    @Max(value = 3, message = "A prioridade máxima é 3")
    Short prioridade,

    @NotNull(message = "A lista de tecnologias é obrigatória")
    List<@NotNull @Positive Integer> tecnologiaIds

) {}
