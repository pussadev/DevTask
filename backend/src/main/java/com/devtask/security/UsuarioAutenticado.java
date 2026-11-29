
package com.devtask.security;

import java.security.Principal;

public record UsuarioAutenticado(
        Integer id,
        String email
) implements Principal {

    public UsuarioAutenticado {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Identificador de usuario invalido"
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "E-mail de usuario invalido"
            );
        }
    }

    @Override
    public String getName() {
        return email;
    }
}
