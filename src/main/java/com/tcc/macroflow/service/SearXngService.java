package com.tcc.macroflow.service;

import com.tcc.macroflow.dto.RespostaSear;
import com.tcc.macroflow.dto.ResultadoPesquisaDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;


@Service
public class SearXngService {
    private final RestClient restClient;


    public SearXngService(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<ResultadoPesquisaDTO> pesquisar(String pesquisa){
        RespostaSear resposta = restClient.get()
                .uri("http://localhost:8081/search?q={pesquisa}&format=json", pesquisa)
                .retrieve()
                .body(RespostaSear.class);

        if(resposta != null) {
            return resposta.
                    results().
                    stream().
                    limit(5).
                    toList();
        }
        return null;
    }
}
