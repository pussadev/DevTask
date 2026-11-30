package com.devtask.service;

import com.devtask.dto.TarefaRequestDTO;
import com.devtask.dto.TarefaResponseDTO;

import com.devtask.exception.RecursoNaoEncontradoException;

import com.devtask.model.StatusTarefa;
import com.devtask.structures.queue.Fila;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProcessamentoFilaService {

    private final TarefaEstruturadaService tarefaEstruturadaService;
    private final TarefaService tarefaService;

    public ProcessamentoFilaService(
            TarefaEstruturadaService tarefaEstruturadaService,
            TarefaService tarefaService
    ) {
        this.tarefaEstruturadaService = tarefaEstruturadaService;
        this.tarefaService = tarefaService;
    }

    @Transactional
    public TarefaResponseDTO concluirProxima(
            Integer usuarioId
    ) {

        Fila<TarefaResponseDTO> fila = new Fila<>();

        for (TarefaResponseDTO tarefa :
                tarefaEstruturadaService.listarFila(usuarioId)) {

            fila.enqueue(tarefa);
        }

        TarefaResponseDTO proxima = fila.dequeue();

        if (proxima == null) {

            throw new RecursoNaoEncontradoException(
                    "Não existem tarefas pendentes na fila."
            );
        }

        TarefaRequestDTO atualizacao = new TarefaRequestDTO(
                proxima.titulo(),
                proxima.prazo(),
                StatusTarefa.CONCLUIDA,
                proxima.minutos()
        );

        return tarefaService.atualizar(
                proxima.id(),
                usuarioId,
                atualizacao
        );
    }
}