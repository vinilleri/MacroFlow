package com.tcc.macroflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@AllArgsConstructor
@Data
public class AssistenteDTO {
    private String mensagemUsuario;
    private String mensagemIa;
    private Integer posicao;
    private Integer totalRamificacao;
    private Long id;
}
