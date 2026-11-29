
package com.devtask.service;

import com.devtask.dto.CategoriaResponseDTO;
import com.devtask.dto.MetaRequestDTO;
import com.devtask.dto.MetaResponseDTO;
import com.devtask.dto.TecnologiaResponseDTO;

import com.devtask.exception.RecursoNaoEncontradoException;

import com.devtask.model.Categoria;
import com.devtask.model.Meta;
import com.devtask.model.MetaTecnologia;
import com.devtask.model.Tecnologia;
import com.devtask.model.Usuario;

import com.devtask.repository.CategoriaRepository;
import com.devtask.repository.MetaRepository;
import com.devtask.repository.MetaTecnologiaRepository;
import com.devtask.repository.TecnologiaRepository;
import com.devtask.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MetaService {

    private final MetaRepository metaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final TecnologiaRepository tecnologiaRepository;
    private final MetaTecnologiaRepository metaTecnologiaRepository;
    private final EntityManager entityManager;

    public MetaService(
            MetaRepository metaRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            TecnologiaRepository tecnologiaRepository,
            MetaTecnologiaRepository metaTecnologiaRepository,
            EntityManager entityManager
    ) {
        this.metaRepository = metaRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.tecnologiaRepository = tecnologiaRepository;
        this.metaTecnologiaRepository = metaTecnologiaRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public MetaResponseDTO cadastrar(
            Integer usuarioId,
            MetaRequestDTO dto
    ) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Usuário não encontrado"
                        )
                );

        Categoria categoria = buscarCategoria(dto.categoriaId());

        List<Tecnologia> tecnologias =
                buscarTecnologias(dto.tecnologiaIds());

        Meta meta = new Meta(
                usuario,
                categoria,
                dto.titulo().strip(),
                dto.prazo(),
                dto.prioridade()
        );

        Meta metaSalva = metaRepository.saveAndFlush(meta);

        for (Tecnologia tecnologia : tecnologias) {

            metaTecnologiaRepository.save(
                    new MetaTecnologia(metaSalva, tecnologia)
            );
        }

        metaTecnologiaRepository.flush();

        entityManager.refresh(metaSalva);

        return converterParaDTO(metaSalva);
    }

    @Transactional(readOnly = true)
    public List<MetaResponseDTO> listar(Integer usuarioId) {

        return metaRepository
                .findByUsuarioIdOrderByPrazoAsc(usuarioId)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public MetaResponseDTO buscarPorId(
            Integer id,
            Integer usuarioId
    ) {

        return converterParaDTO(
                buscarEntidade(id, usuarioId)
        );
    }

    @Transactional
    public MetaResponseDTO atualizar(
            Integer id,
            Integer usuarioId,
            MetaRequestDTO dto
    ) {

        Meta meta = buscarEntidade(id, usuarioId);

        Categoria categoria =
                buscarCategoria(dto.categoriaId());

        List<Tecnologia> tecnologias =
                buscarTecnologias(dto.tecnologiaIds());

        meta.setTitulo(dto.titulo().strip());
        meta.setCategoria(categoria);
        meta.setPrazo(dto.prazo());
        meta.setPrioridade(dto.prioridade());

        metaRepository.save(meta);

        Set<Integer> tecnologiasAtuais =
                metaTecnologiaRepository.findByMetaId(id)
                        .stream()
                        .map(associacao ->
                                associacao.getTecnologia().getId())
                        .collect(Collectors.toCollection(
                                LinkedHashSet::new
                        ));

        Set<Integer> tecnologiasDesejadas =
                tecnologias.stream()
                        .map(Tecnologia::getId)
                        .collect(Collectors.toCollection(
                                LinkedHashSet::new
                        ));

        for (Integer tecnologiaId : tecnologiasAtuais) {

            if (!tecnologiasDesejadas.contains(tecnologiaId)) {

                metaTecnologiaRepository
                        .deleteByMetaIdAndTecnologiaId(
                                id,
                                tecnologiaId
                        );
            }
        }

        for (Tecnologia tecnologia : tecnologias) {

            if (!tecnologiasAtuais.contains(tecnologia.getId())) {

                metaTecnologiaRepository.save(
                        new MetaTecnologia(meta, tecnologia)
                );
            }
        }

        metaTecnologiaRepository.flush();

        entityManager.refresh(meta);

        return converterParaDTO(meta);
    }

    @Transactional
    public void excluir(
            Integer id,
            Integer usuarioId
    ) {

        Meta meta = buscarEntidade(id, usuarioId);

        metaRepository.delete(meta);
    }

    private Meta buscarEntidade(
            Integer id,
            Integer usuarioId
    ) {

        return metaRepository
                .findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Meta não encontrada"
                        )
                );
    }

    private Categoria buscarCategoria(Integer categoriaId) {

        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Categoria não encontrada"
                        )
                );
    }

    private List<Tecnologia> buscarTecnologias(
            List<Integer> tecnologiaIds
    ) {

        Set<Integer> idsUnicos =
                new LinkedHashSet<>(tecnologiaIds);

        return idsUnicos.stream()
                .map(id -> tecnologiaRepository.findById(id)
                        .orElseThrow(() ->
                                new RecursoNaoEncontradoException(
                                        "Tecnologia não encontrada: " + id
                                )
                        ))
                .toList();
    }

    private MetaResponseDTO converterParaDTO(Meta meta) {

        CategoriaResponseDTO categoria =
                new CategoriaResponseDTO(
                        meta.getCategoria().getId(),
                        meta.getCategoria().getNome()
                );

        List<TecnologiaResponseDTO> tecnologias =
                metaTecnologiaRepository
                        .findByMetaId(meta.getId())
                        .stream()
                        .map(associacao ->
                                new TecnologiaResponseDTO(
                                        associacao.getTecnologia().getId(),
                                        associacao.getTecnologia().getNome()
                                )
                        )
                        .toList();

        return new MetaResponseDTO(
                meta.getId(),
                meta.getTitulo(),
                meta.getPrazo(),
                meta.getPrioridade(),
                meta.getProgresso(),
                categoria,
                tecnologias
        );
    }
}
