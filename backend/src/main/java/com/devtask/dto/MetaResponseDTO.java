
package com.devtask.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MetaResponseDTO(

    Integer id,
    String titulo,
    LocalDate prazo,
    Short prioridade,
    BigDecimal progresso,
    CategoriaResponseDTO categoria,
    List<TecnologiaResponseDTO> tecnologias

) {}
