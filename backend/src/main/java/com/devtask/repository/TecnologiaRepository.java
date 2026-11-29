
package com.devtask.repository;

import com.devtask.model.Tecnologia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface TecnologiaRepository
        extends JpaRepository<Tecnologia, Integer> {

    Optional<Tecnologia> findByNome(String nome);

    boolean existsByNome(String nome);

    List<Tecnologia> findAllByOrderByNomeAsc();
}
