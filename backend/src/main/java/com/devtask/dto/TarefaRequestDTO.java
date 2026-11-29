
package com.devtask.dto;

import com.devtask.model.StatusTarefa;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record TarefaRequestDTO(

    @NotBlank(message = "O título é obrigatório")
    @Size(max = 120,
          message = "O título deve ter até 120 caracteres")
    String titulo,

    @NotNull(message = "O prazo é obrigatório")
    LocalDate prazo,

    @NotNull(message = "O status é obrigatório")
    StatusTarefa status,

    @NotNull(message = "O tempo de estudo é obrigatório")
    @PositiveOrZero(message = "O tempo não pode ser negativo")
    Integer minutos

) {}
