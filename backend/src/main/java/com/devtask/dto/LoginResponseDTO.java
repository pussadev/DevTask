
package com.devtask.dto;

public record LoginResponseDTO(

    String token,
    String tipo,
    Long expiresIn,
    UsuarioResponseDTO usuario

) {}
