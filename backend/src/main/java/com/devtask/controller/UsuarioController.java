
package com.devtask.controller;

import com.devtask.dto.UsuarioRequestDTO;
import com.devtask.dto.UsuarioResponseDTO;
import com.devtask.security.UsuarioAutenticado;
import com.devtask.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrar(
            @Valid @RequestBody UsuarioRequestDTO dto
    ) {

        UsuarioResponseDTO usuario =
                usuarioService.cadastrar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuario);
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> buscarPerfil(
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                usuarioService.buscarPorId(
                        usuario.id()
                )
        );
    }
}
