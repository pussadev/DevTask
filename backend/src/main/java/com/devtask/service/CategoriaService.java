
package com.devtask.service;

import com.devtask.dto.CategoriaRequestDTO;
import com.devtask.dto.CategoriaResponseDTO;

import com.devtask.exception.ConflitoException;
import com.devtask.exception.RecursoNaoEncontradoException;

import com.devtask.model.Categoria;
import com.devtask.repository.CategoriaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(
            CategoriaRepository categoriaRepository
    ) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional
    public CategoriaResponseDTO cadastrar(
            CategoriaRequestDTO dto
    ) {

        String nome = dto.nome().strip();

        if (categoriaRepository.existsByNome(nome)) {

            throw new ConflitoException(
                    "Esta categoria já está cadastrada"
            );
        }

        Categoria categoria = new Categoria(nome);

        Categoria categoriaSalva =
                categoriaRepository.save(categoria);

        return converterParaDTO(categoriaSalva);
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponseDTO> listar() {

        return categoriaRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponseDTO buscarPorId(Integer id) {

        return converterParaDTO(buscarEntidade(id));
    }

    @Transactional
    public CategoriaResponseDTO atualizar(
            Integer id,
            CategoriaRequestDTO dto
    ) {

        Categoria categoria = buscarEntidade(id);

        String nome = dto.nome().strip();

        categoriaRepository.findByNome(nome)
                .filter(existente ->
                        !existente.getId().equals(id))
                .ifPresent(existente -> {

                    throw new ConflitoException(
                            "Esta categoria já está cadastrada"
                    );
                });

        categoria.setNome(nome);

        Categoria categoriaAtualizada =
                categoriaRepository.save(categoria);

        return converterParaDTO(categoriaAtualizada);
    }

    @Transactional
    public void excluir(Integer id) {

        Categoria categoria = buscarEntidade(id);

        categoriaRepository.delete(categoria);
    }

    private Categoria buscarEntidade(Integer id) {

        return categoriaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Categoria não encontrada"
                        )
                );
    }

    private CategoriaResponseDTO converterParaDTO(
            Categoria categoria
    ) {

        return new CategoriaResponseDTO(
                categoria.getId(),
                categoria.getNome()
        );
    }
}
