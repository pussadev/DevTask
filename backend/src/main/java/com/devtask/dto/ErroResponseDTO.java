
package com.devtask.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErroResponseDTO(

        LocalDateTime timestamp,

        Integer status,

        String erro,

        String mensagem,

        String caminho,

        Map<String, String> campos

) {
}
