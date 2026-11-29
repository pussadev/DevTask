
package com.devtask.service;

import com.devtask.dto.TarefaRequestDTO;
import com.devtask.dto.TarefaResponseDTO;

import com.devtask.exception.RecursoNaoEncontradoException;

import com.devtask.model.Meta;
import com.devtask.model.Tarefa;

import com.devtask.repository.MetaRepository;
import com.devtask.repository.TarefaRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final MetaRepository metaRepository;
    private final EntityManager entityManager;

    public TarefaService(
            TarefaRepository tarefaRepository,
            MetaRepository metaRepository,
            EntityManager entityManager
    ) {
        this.tarefaRepository = tarefaRepository;
        this.metaRepository = metaRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public TarefaResponseDTO cadastrar(
            Integer metaId,
            Integer usuarioId,
            TarefaRequestDTO dto
    ) {

        Meta meta = buscarMeta(metaId, usuarioId);

        Tarefa tarefa = new Tarefa(
                meta,
                dto.titulo().strip(),
                dto.prazo()
        );

        tarefa.setStatus(dto.status());
        tarefa.setMinutos(dto.minutos());

        Tarefa tarefaSalva =
                tarefaRepository.saveAndFlush(tarefa);

        entityManager.refresh(tarefaSalva);
        entityManager.refresh(meta);

        return converterParaDTO(tarefaSalva);
    }

    @Transactional(readOnly = true)
    public List<TarefaResponseDTO> listarPorMeta(
            Integer metaId,
            Integer usuarioId
    ) {

        buscarMeta(metaId, usuarioId);

        return tarefaRepository
                .findByMetaIdOrderByPrazoAsc(metaId)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TarefaResponseDTO> listarPorUsuario(
            Integer usuarioId
    ) {

        return tarefaRepository
                .findByMetaUsuarioId(usuarioId)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TarefaResponseDTO buscarPorId(
            Integer id,
            Integer usuarioId
    ) {

        return converterParaDTO(
                buscarEntidade(id, usuarioId)
        );
    }

    @Transactional
    public TarefaResponseDTO atualizar(
            Integer id,
            Integer usuarioId,
            TarefaRequestDTO dto
    ) {

        Tarefa tarefa = buscarEntidade(id, usuarioId);

        tarefa.setTitulo(dto.titulo().strip());
        tarefa.setPrazo(dto.prazo());
        tarefa.setStatus(dto.status());
        tarefa.setMinutos(dto.minutos());

        Tarefa tarefaAtualizada =
                tarefaRepository.saveAndFlush(tarefa);

        entityManager.refresh(tarefaAtualizada);
        entityManager.refresh(tarefaAtualizada.getMeta());

        return converterParaDTO(tarefaAtualizada);
    }

    @Transactional
    public void excluir(
            Integer id,
            Integer usuarioId
    ) {

        Tarefa tarefa = buscarEntidade(id, usuarioId);

        Meta meta = tarefa.getMeta();

        tarefaRepository.delete(tarefa);
        tarefaRepository.flush();

        entityManager.refresh(meta);
    }

    private Meta buscarMeta(
            Integer metaId,
            Integer usuarioId
    ) {

        return metaRepository
                .findByIdAndUsuarioId(metaId, usuarioId)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Meta não encontrada"
                        )
                );
    }

    private Tarefa buscarEntidade(
            Integer id,
            Integer usuarioId
    ) {

        return tarefaRepository
                .findByIdAndMetaUsuarioId(id, usuarioId)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Tarefa não encontrada"
                        )
                );
    }

    private TarefaResponseDTO converterParaDTO(
            Tarefa tarefa
    ) {

        return new TarefaResponseDTO(
                tarefa.getId(),
                tarefa.getMeta().getId(),
                tarefa.getTitulo(),
                tarefa.getPrazo(),
                tarefa.getStatus(),
                tarefa.getMinutos(),
                tarefa.getCriadaEm()
        );
    }
}
