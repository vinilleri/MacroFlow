package com.tcc.macroflow.ia.tools;

import com.tcc.macroflow.dto.ResultadoPesquisaDTO;
import com.tcc.macroflow.service.Crawl4AIService;
import com.tcc.macroflow.service.SearXngService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PesquisaTools {
    private final SearXngService searXngService;
    private final Crawl4AIService crawl4AIService;
    public PesquisaTools(SearXngService searXngService, Crawl4AIService crawl4AIService) {
        this.searXngService = searXngService;
        this.crawl4AIService = crawl4AIService;
    }

    @Tool(description = """
    Utilize esta ferramenta quando:
    - Não possuir informações suficientes para responder à pergunta do usuário.
    - O usuário solicitar a criação de uma comida e não fornecer detalhes suficientes
      para identificar corretamente o alimento.

    A ferramenta realizará uma pesquisa na web e retornará até 5 resultados,
    contendo título, URL e descrição.

    Analise os resultados e selecione apenas o mais relevante para a solicitação
    do usuário. Em seguida, utilize a ferramenta de Crawl para extrair o conteúdo
    completo da página selecionada em formato Markdown.

    Utilize o conteúdo extraído como fonte para elaborar sua resposta.
    Se nenhum resultado for relevante, não escolha uma página aleatória.
    """)
    public List<ResultadoPesquisaDTO> pesquisar(String pesquisa){
      return  searXngService.pesquisar(pesquisa);
    }
    @Tool(description = """
            Utilize esta ferramenta após a ferramenta de pesquisa na web,
            quando identificar um resultado relevante para a solicitação do usuário.
            
            Informe a URL de apenas uma página por chamada.
            A ferramenta retornará o conteúdo extraído da página em formato Markdown.
            
            Utilize esse conteúdo como fonte para elaborar sua resposta.
            """)
    public String ferramentaCrawl(String url){
        return crawl4AIService.resultadoCrawl(url);
    }


}
