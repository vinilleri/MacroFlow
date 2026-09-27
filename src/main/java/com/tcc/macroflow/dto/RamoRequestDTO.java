package com.tcc.macroflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RamoRequestDTO {
    private Long conversaid;
    private Long primeiraMensagemId;
    private Long ultimaMensagemId;
    private Long ramoPai;
}
