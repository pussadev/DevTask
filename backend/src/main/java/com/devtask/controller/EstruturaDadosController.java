package com.devtask.controller;

import com.devtask.dto.MetaResponseDTO;
import com.devtask.dto.TarefaResponseDTO;

import com.devtask.security.UsuarioAutenticado;

import com.devtask.service.MetaEstruturadaService;
import com.devtask.service.TarefaEstruturadaService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EstruturaDadosController {

    private final TarefaEstruturadaService tarefaService;
    private final MetaEstruturadaService metaService;

    public EstruturaDadosController(
            TarefaEstruturadaService tarefaService,
            MetaEstruturadaService metaService
    ) {

        this.tarefaService = tarefaService;
        this.metaService = metaService;
    }

    @GetMapping("/tarefas/fila")
    public ResponseEntity<List<TarefaResponseDTO>> listarFila(
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                tarefaService.listarFila(usuario.id())
        );
    }

    @GetMapping("/tarefas/fila/proxima")
    public ResponseEntity<TarefaResponseDTO> consultarProxima(
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                tarefaService.consultarProxima(usuario.id())
        );
    }

    @GetMapping("/tarefas/busca")
    public ResponseEntity<List<TarefaResponseDTO>> buscarPorTitulo(
            @RequestParam("titulo") String titulo,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                tarefaService.buscarPorTitulo(
                        usuario.id(),
                        titulo
                )
        );
    }

    @GetMapping("/tarefas/busca-binaria/{id}")
    public ResponseEntity<TarefaResponseDTO> buscarPorIdBinario(
            @PathVariable("id") Integer id,
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                tarefaService.buscarPorIdBinario(
                        usuario.id(),
                        id
                )
        );
    }

    @GetMapping("/tarefas/ordenadas")
    public ResponseEntity<List<TarefaResponseDTO>> ordenarTarefas(
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                tarefaService.listarOrdenados(usuario.id())
        );
    }

    @GetMapping("/metas/ordenadas")
    public ResponseEntity<List<MetaResponseDTO>> ordenarMetas(
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                metaService.listarOrdenados(usuario.id())
        );
    }
}