
package com.devtask.controller;

import com.devtask.dto.TarefaRequestDTO;
import com.devtask.dto.TarefaResponseDTO;
import com.devtask.security.UsuarioAutenticado;
import com.devtask.service.TarefaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @PostMapping("/metas/{metaId}/tarefas")
    public ResponseEntity<TarefaResponseDTO> cadastrar(
            @PathVariable("metaId") Integer metaId,
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody TarefaRequestDTO dto
    ) {

        TarefaResponseDTO tarefa = tarefaService.cadastrar(
                metaId,
                usuario.id(),
                dto
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(tarefa);
    }

    @GetMapping("/metas/{metaId}/tarefas")
    public ResponseEntity<List<TarefaResponseDTO>> listarPorMeta(
            @PathVariable("metaId") Integer metaId,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                tarefaService.listarPorMeta(
                        metaId,
                        usuario.id()
                )
        );
    }

    @GetMapping("/tarefas")
    public ResponseEntity<List<TarefaResponseDTO>> listarPorUsuario(
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                tarefaService.listarPorUsuario(
                        usuario.id()
                )
        );
    }

    @GetMapping("/tarefas/{id}")
    public ResponseEntity<TarefaResponseDTO> buscarPorId(
            @PathVariable("id") Integer id,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                tarefaService.buscarPorId(
                        id,
                        usuario.id()
                )
        );
    }

    @PutMapping("/tarefas/{id}")
    public ResponseEntity<TarefaResponseDTO> atualizar(
            @PathVariable("id") Integer id,
            @AuthenticationPrincipal UsuarioAutenticado usuario,
            @Valid @RequestBody TarefaRequestDTO dto
    ) {

        return ResponseEntity.ok(
                tarefaService.atualizar(
                        id,
                        usuario.id(),
                        dto
                )
        );
    }

    @DeleteMapping("/tarefas/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable("id") Integer id,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        tarefaService.excluir(
                id,
                usuario.id()
        );

        return ResponseEntity.noContent().build();
    }
}
