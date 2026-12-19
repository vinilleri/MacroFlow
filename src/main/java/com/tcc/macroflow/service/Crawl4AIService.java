package com.tcc.macroflow.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class Crawl4AIService {
    private final RestClient restClient;
    @Value("${api.crawl4ai.token.secret}")
    private String token;
    public Crawl4AIService(RestClient restClient) {
        this.restClient = restClient;
    }

    public String resultadoCrawl(String url){
        Map<String,Object> corpo = Map.of(
                "urls", url,
                "crawler_config", Map.of(
                        "type", "CrawlerRunConfig",
                        "params", Map.of(
                            "stream", false,
                                "cache_mode", "bypass"
                        )
                )
        );
        String resposta = restClient.post()
                .uri("http://localhost:11235/crawl")
                .header("Authorization","Bearer "+token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(corpo)
                .retrieve()
                .body(String.class);

        return resposta == null || resposta.isBlank() ? null: resposta;
    }
}
