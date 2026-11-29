
package com.devtask.controller;

import com.devtask.dto.TecnologiaRequestDTO;
import com.devtask.dto.TecnologiaResponseDTO;
import com.devtask.service.TecnologiaService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tecnologias")
public class TecnologiaController {

    private final TecnologiaService tecnologiaService;

    public TecnologiaController(
            TecnologiaService tecnologiaService
    ) {
        this.tecnologiaService = tecnologiaService;
    }

    @PostMapping
    public ResponseEntity<TecnologiaResponseDTO> cadastrar(
            @Valid @RequestBody TecnologiaRequestDTO dto
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(tecnologiaService.cadastrar(dto));
    }

    @GetMapping
    public ResponseEntity<List<TecnologiaResponseDTO>> listar() {

        return ResponseEntity.ok(
                tecnologiaService.listar()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<TecnologiaResponseDTO> buscarPorId(
            @PathVariable("id") Integer id
    ) {

        return ResponseEntity.ok(
                tecnologiaService.buscarPorId(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<TecnologiaResponseDTO> atualizar(
            @PathVariable("id") Integer id,
            @Valid @RequestBody TecnologiaRequestDTO dto
    ) {

        return ResponseEntity.ok(
                tecnologiaService.atualizar(id, dto)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable("id") Integer id
    ) {

        tecnologiaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
