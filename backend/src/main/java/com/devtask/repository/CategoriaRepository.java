
package com.devtask.repository;

import com.devtask.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface CategoriaRepository
        extends JpaRepository<Categoria, Integer> {

    Optional<Categoria> findByNome(String nome);

    boolean existsByNome(String nome);

    List<Categoria> findAllByOrderByNomeAsc();
}
