
package com.devtask.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.math.BigDecimal;

@Entity
@Table(name = "Meta", schema = "dbo")
public class Meta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @Nationalized
    @Column(name = "titulo", nullable = false, length = 120)
    private String titulo;

    @Column(name = "prazo", nullable = false)
    private LocalDate prazo;

    @JdbcTypeCode(SqlTypes.TINYINT)
    @Column(name = "prioridade", nullable = false)
    private Short prioridade;

    @Column(
        name = "progresso",
        nullable = false,
        precision = 5,
        scale = 2,
        insertable = false,
        updatable = false
    )
    private BigDecimal progresso;

    // Construtor vazio
    public Meta() {
    }

    // Construtor parametrizado
    public Meta(Usuario usuario, Categoria categoria,
                String titulo, LocalDate prazo,
                Short prioridade) {

        this.usuario = usuario;
        this.categoria = categoria;
        this.titulo = titulo;
        this.prazo = prazo;
        this.prioridade = prioridade;
    }

    // Getters e Setters
    public Integer getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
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

    public Short getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Short prioridade) {
        this.prioridade = prioridade;
    }

    public BigDecimal getProgresso() {
        return progresso;
    }
}
