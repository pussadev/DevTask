
package com.devtask.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "Tecnologia", schema = "dbo")
public class Tecnologia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Nationalized
    @Column(name = "nome", nullable = false, unique = true, length = 80)
    private String nome;

    // Construtor vazio
    public Tecnologia() {
    }

    // Construtor parametrizado
    public Tecnologia(String nome) {
        this.nome = nome;
    }

    // Getters e Setters
    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
