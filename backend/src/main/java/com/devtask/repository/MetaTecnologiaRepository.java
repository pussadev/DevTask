
package com.devtask.repository;

import com.devtask.model.MetaTecnologia;
import com.devtask.model.MetaTecnologiaId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MetaTecnologiaRepository
        extends JpaRepository<MetaTecnologia, MetaTecnologiaId> {

    List<MetaTecnologia> findByMetaId(Integer metaId);

    List<MetaTecnologia> findByTecnologiaId(
        Integer tecnologiaId
    );

    boolean existsByMetaIdAndTecnologiaId(
        Integer metaId, Integer tecnologiaId
    );

    long countByMetaId(Integer metaId);

    void deleteByMetaIdAndTecnologiaId(
        Integer metaId, Integer tecnologiaId
    );
}
