
package com.devtask.repository;

import com.devtask.model.Meta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MetaRepository
        extends JpaRepository<Meta, Integer> {

    List<Meta> findByUsuarioId(Integer usuarioId);

    List<Meta> findByUsuarioIdAndCategoriaId(
        Integer usuarioId, Integer categoriaId
    );

    List<Meta> findByUsuarioIdOrderByPrazoAsc(
        Integer usuarioId
    );

    List<Meta> findByUsuarioIdOrderByPrioridadeDesc(
        Integer usuarioId
    );

    List<Meta> findByUsuarioIdAndPrazoBefore(
        Integer usuarioId, LocalDate prazo
    );

    Optional<Meta> findByIdAndUsuarioId(
        Integer id, Integer usuarioId
    );

    long countByUsuarioId(Integer usuarioId);
}
