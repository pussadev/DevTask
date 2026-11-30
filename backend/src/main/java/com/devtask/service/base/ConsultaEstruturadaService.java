package com.devtask.service.base;

import com.devtask.interfaces.ConsultaEstruturada;

import java.util.List;
import java.util.Objects;

/**
 * Classe abstrata que define o fluxo comum
 * das consultas estruturadas.
 *
 * As subclasses definem como os dados sao
 * carregados e qual algoritmo sera utilizado.
 */
public abstract class ConsultaEstruturadaService<T>
        implements ConsultaEstruturada<T> {

    @Override
    public List<T> listarOrdenados(Integer usuarioId) {

        Objects.requireNonNull(
                usuarioId,
                "O usuario nao pode ser nulo."
        );

        List<T> elementos = carregarDados(usuarioId);

        return ordenarDados(elementos);
    }

    protected abstract List<T> carregarDados(
            Integer usuarioId
    );

    protected abstract List<T> ordenarDados(
            List<T> elementos
    );
}