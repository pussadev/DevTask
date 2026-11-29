
package com.devtask.service;

import com.devtask.dto.TecnologiaRequestDTO;
import com.devtask.dto.TecnologiaResponseDTO;

import com.devtask.exception.ConflitoException;
import com.devtask.exception.RecursoNaoEncontradoException;

import com.devtask.model.Tecnologia;
import com.devtask.repository.TecnologiaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TecnologiaService {

    private final TecnologiaRepository tecnologiaRepository;

    public TecnologiaService(
            TecnologiaRepository tecnologiaRepository
    ) {
        this.tecnologiaRepository = tecnologiaRepository;
    }

    @Transactional
    public TecnologiaResponseDTO cadastrar(
            TecnologiaRequestDTO dto
    ) {

        String nome = dto.nome().strip();

        if (tecnologiaRepository.existsByNome(nome)) {

            throw new ConflitoException(
                    "Esta tecnologia já está cadastrada"
            );
        }

        Tecnologia tecnologia = new Tecnologia(nome);

        Tecnologia tecnologiaSalva =
                tecnologiaRepository.save(tecnologia);

        return converterParaDTO(tecnologiaSalva);
    }

    @Transactional(readOnly = true)
    public List<TecnologiaResponseDTO> listar() {

        return tecnologiaRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TecnologiaResponseDTO buscarPorId(Integer id) {

        return converterParaDTO(buscarEntidade(id));
    }

    @Transactional
    public TecnologiaResponseDTO atualizar(
            Integer id,
            TecnologiaRequestDTO dto
    ) {

        Tecnologia tecnologia = buscarEntidade(id);

        String nome = dto.nome().strip();

        tecnologiaRepository.findByNome(nome)
                .filter(existente ->
                        !existente.getId().equals(id))
                .ifPresent(existente -> {

                    throw new ConflitoException(
                            "Esta tecnologia já está cadastrada"
                    );
                });

        tecnologia.setNome(nome);

        Tecnologia tecnologiaAtualizada =
                tecnologiaRepository.save(tecnologia);

        return converterParaDTO(tecnologiaAtualizada);
    }

    @Transactional
    public void excluir(Integer id) {

        Tecnologia tecnologia = buscarEntidade(id);

        tecnologiaRepository.delete(tecnologia);
    }

    private Tecnologia buscarEntidade(Integer id) {

        return tecnologiaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Tecnologia não encontrada"
                        )
                );
    }

    private TecnologiaResponseDTO converterParaDTO(
            Tecnologia tecnologia
    ) {

        return new TecnologiaResponseDTO(
                tecnologia.getId(),
                tecnologia.getNome()
        );
    }
}
