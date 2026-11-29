
package com.devtask.repository;

import com.devtask.model.Tarefa;
import com.devtask.model.StatusTarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface TarefaRepository
        extends JpaRepository<Tarefa, Integer> {

    List<Tarefa> findByMetaId(Integer metaId);

    List<Tarefa> findByMetaIdAndStatus(
        Integer metaId, StatusTarefa status
    );

    List<Tarefa> findByMetaIdOrderByPrazoAsc(
        Integer metaId
    );

    List<Tarefa> findByMetaUsuarioId(
        Integer usuarioId
    );

    List<Tarefa> findByMetaUsuarioIdAndStatus(
        Integer usuarioId, StatusTarefa status
    );

    List<Tarefa> findByMetaUsuarioIdAndPrazoBeforeAndStatusNot(
        Integer usuarioId, LocalDate prazo, StatusTarefa status
    );

    Optional<Tarefa> findByIdAndMetaUsuarioId(
        Integer id, Integer usuarioId
    );

    long countByMetaId(Integer metaId);

    long countByMetaIdAndStatus(
        Integer metaId, StatusTarefa status
    );
}
