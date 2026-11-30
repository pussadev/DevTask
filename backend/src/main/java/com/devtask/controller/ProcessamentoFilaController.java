package com.devtask.controller;

import com.devtask.dto.TarefaResponseDTO;

import com.devtask.security.UsuarioAutenticado;
import com.devtask.service.ProcessamentoFilaService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tarefas/fila")
public class ProcessamentoFilaController {

    private final ProcessamentoFilaService processamentoFilaService;

    public ProcessamentoFilaController(
            ProcessamentoFilaService processamentoFilaService
    ) {

        this.processamentoFilaService =
                processamentoFilaService;
    }

    @PatchMapping("/concluir")
    public ResponseEntity<TarefaResponseDTO> concluirProxima(
            @AuthenticationPrincipal UsuarioAutenticado usuario
    ) {

        return ResponseEntity.ok(
                processamentoFilaService.concluirProxima(
                        usuario.id()
                )
        );
    }
}