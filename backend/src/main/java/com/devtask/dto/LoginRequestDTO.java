
package com.devtask.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO(

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Informe um e-mail válido")
    @Size(max = 254, message = "E-mail muito longo")
    String email,

    @NotBlank(message = "A senha é obrigatória")
    @Size(max = 64, message = "Senha muito longa")
    String senha

) {}
