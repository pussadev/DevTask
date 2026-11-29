
package com.devtask.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TecnologiaRequestDTO(

    @NotBlank(message = "O nome da tecnologia é obrigatório")
    @Size(max = 80,
          message = "O nome deve ter até 80 caracteres")
    String nome

) {}
