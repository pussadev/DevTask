
package com.devtask.dto;

import com.devtask.model.StatusTarefa;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TarefaResponseDTO(

    Integer id,
    Integer metaId,
    String titulo,
    LocalDate prazo,
    StatusTarefa status,
    Integer minutos,
    LocalDateTime criadaEm

) {}
