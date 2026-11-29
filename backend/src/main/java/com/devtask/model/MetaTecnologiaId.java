
package com.devtask.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class MetaTecnologiaId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "meta_id")
    private Integer metaId;

    @Column(name = "tecnologia_id")
    private Integer tecnologiaId;

    // Construtor vazio
    public MetaTecnologiaId() {
    }

    // Construtor parametrizado
    public MetaTecnologiaId(Integer metaId, Integer tecnologiaId) {
        this.metaId = metaId;
        this.tecnologiaId = tecnologiaId;
    }

    // Getters e Setters
    public Integer getMetaId() {
        return metaId;
    }

    public void setMetaId(Integer metaId) {
        this.metaId = metaId;
    }

    public Integer getTecnologiaId() {
        return tecnologiaId;
    }

    public void setTecnologiaId(Integer tecnologiaId) {
        this.tecnologiaId = tecnologiaId;
    }

    // Comparacao entre objetos
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof MetaTecnologiaId other)) {
            return false;
        }

        return Objects.equals(metaId, other.metaId)
            && Objects.equals(tecnologiaId, other.tecnologiaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(metaId, tecnologiaId);
    }
}
