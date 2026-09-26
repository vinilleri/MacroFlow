package com.tcc.macroflow.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConversaDTO {
    private Long id;

    private String titulo;

    private LocalDateTime dataHora;

    private LocalDateTime dataAtualizacao;
}
