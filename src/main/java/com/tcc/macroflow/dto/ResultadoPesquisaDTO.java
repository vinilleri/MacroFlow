package com.tcc.macroflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResultadoPesquisaDTO {
    //vou deixar em inglês pra combinar com a resposta da api
    String title;
    String url;
    String content;

}
