
package com.devtask.controller;

import com.devtask.dto.MetaRequestDTO;
import com.devtask.dto.MetaResponseDTO;
import com.devtask.security.UsuarioAutenticado;
import com.devtask.service.MetaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/metas")
public class MetaController {

    private final MetaService metaService;

    public MetaController(MetaService metaService) {
        this.metaService = metaService;
    }

    @PostMapping
    public ResponseEntity<MetaResponseDTO> cadastrar(
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody MetaRequestDTO dto
    ) {

        MetaResponseDTO meta = metaService.cadastrar(
                usuario.id(),
                dto
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(meta);
    }

    @GetMapping
    public ResponseEntity<List<MetaResponseDTO>> listar(
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                metaService.listar(usuario.id())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<MetaResponseDTO> buscarPorId(
            @PathVariable("id") Integer id,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                metaService.buscarPorId(
                        id,
                        usuario.id()
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<MetaResponseDTO> atualizar(
            @PathVariable("id") Integer id,
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody MetaRequestDTO dto
    ) {

        return ResponseEntity.ok(
                metaService.atualizar(
                        id,
                        usuario.id(),
                        dto
                )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable("id") Integer id,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        metaService.excluir(
                id,
                usuario.id()
        );

        return ResponseEntity.noContent().build();
    }
}
