package com.devtask.interfaces;

import java.util.List;

/**
 * Contrato para consultas estruturadas de dados.
 *
 * Permite diferentes implementacoes de ordenacao
 * utilizando polimorfismo e generics.
 */
public interface ConsultaEstruturada<T> {

    List<T> listarOrdenados(Integer usuarioId);
}