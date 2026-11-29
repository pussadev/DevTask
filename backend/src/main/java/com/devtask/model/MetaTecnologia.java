
package com.devtask.model;

import jakarta.persistence.*;

@Entity
@Table(name = "MetaTecnologia", schema = "dbo")
public class MetaTecnologia {

    @EmbeddedId
    private MetaTecnologiaId id = new MetaTecnologiaId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("metaId")
    @JoinColumn(name = "meta_id", nullable = false)
    private Meta meta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("tecnologiaId")
    @JoinColumn(name = "tecnologia_id", nullable = false)
    private Tecnologia tecnologia;

    public MetaTecnologia() {
    }

    public MetaTecnologia(Meta meta, Tecnologia tecnologia) {
        this.meta = meta;
        this.tecnologia = tecnologia;
        this.id = new MetaTecnologiaId(
            meta.getId(),
            tecnologia.getId()
        );
    }

    public MetaTecnologiaId getId() {
        return id;
    }

    public Meta getMeta() {
        return meta;
    }

    public Tecnologia getTecnologia() {
        return tecnologia;
    }
}
