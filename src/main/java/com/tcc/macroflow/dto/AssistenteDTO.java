package com.tcc.macroflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@Data
public class AssistenteDTO {
    private String mensagemUsuario;
    private String mensagemIa;
    private Integer posicao;
    private Integer totalRamificacao;
    private List<Long> idsRamificacoes;
    private Long id;
}
