
package com.devtask.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Tarefa", schema = "dbo")
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "meta_id", nullable = false)
    private Meta meta;

    @Nationalized
    @Column(name = "titulo", nullable = false, length = 120)
    private String titulo;

    @Column(name = "prazo", nullable = false)
    private LocalDate prazo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 15)
    private StatusTarefa status = StatusTarefa.PENDENTE;

    @Column(name = "minutos", nullable = false)
    private Integer minutos = 0;

    @Column(
        name = "criada_em",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private LocalDateTime criadaEm;

    // Construtor vazio
    public Tarefa() {
    }

    // Construtor parametrizado
    public Tarefa(Meta meta, String titulo, LocalDate prazo) {
        this.meta = meta;
        this.titulo = titulo;
        this.prazo = prazo;
    }

    // Getters e Setters
    public Integer getId() {
        return id;
    }

    public Meta getMeta() {
        return meta;
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public LocalDate getPrazo() {
        return prazo;
    }

    public void setPrazo(LocalDate prazo) {
        this.prazo = prazo;
    }

    public StatusTarefa getStatus() {
        return status;
    }

    public void setStatus(StatusTarefa status) {
        this.status = status;
    }

    public Integer getMinutos() {
        return minutos;
    }

    public void setMinutos(Integer minutos) {
        this.minutos = minutos;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }
}
