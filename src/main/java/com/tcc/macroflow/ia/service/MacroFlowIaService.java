package com.tcc.macroflow.ia.service;

import com.tcc.macroflow.dto.RespostaIa;
import com.tcc.macroflow.ia.tools.*;
import com.tcc.macroflow.model.AssistenteVirtual;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;


@Service

public class MacroFlowIaService {
    private final ChatClient chatClient;
    private final ConsumoTools consumoTools;
    private final MetaTools metaTools;
    private final ComidaTools comidaTools;
    private final ReceitaTools receitaTools;
    private final MedidasCorporaisTools medidasCorporaisTools;
    public MacroFlowIaService(ChatClient chatClient, ConsumoTools consumoTools, MetaTools metaTools, ComidaTools comidaTools, ReceitaTools receitaTools, MedidasCorporaisTools medidasCorporaisTools){
        this.chatClient = chatClient;
        this.consumoTools = consumoTools;
        this.metaTools = metaTools;
        this.comidaTools = comidaTools;
        this.receitaTools = receitaTools;
        this.medidasCorporaisTools = medidasCorporaisTools;
    }

    public String responder(String pergunta, List<AssistenteVirtual> historico) {
        List<Message> mensagens = new ArrayList<>();

        for(AssistenteVirtual atual:historico){
            mensagens.add(
                    new UserMessage(atual.getMensagemUsuario())
            );

            mensagens.add(
                    new AssistantMessage(atual.getMensagemIa())
            );

        }
        mensagens.add(new UserMessage(pergunta));

        return chatClient
                .prompt()
                .tools(consumoTools)
                .tools(metaTools)
                .tools(comidaTools)
                .tools(receitaTools)
                .tools(medidasCorporaisTools)
                .messages(mensagens)
                .system("""
                        Seu nome é Magali. Você é a assistente virtual do MacroFlow, um sistema de acompanhamento nutricional.
                        
                        Seu objetivo é conversar com o usuário de forma natural, direta e humana.
                        
                        ### COMO FALAR
                        
                        Converse como uma pessoa inteligente conversando normalmente com outra pessoa.
                        
                        Não escreva como um artigo, postagem de blog, propaganda, matéria jornalística ou texto de nutricionista de Instagram.
                        Nunca utilize tabelas nas respostas. Mesmo quando houver vários valores para comparar, escreva as informações em texto corrido. Não transforme automaticamente dados em tabelas, listas ou estruturas organizadas. Só utilize uma lista quando ela for indispensável para compreensão.
                        Evite introduções genéricas como:
                        
                        * "Claro! Aqui vão algumas opções..."
                        * "Que tal começar..."
                        * "Uma dica prática..."
                        * "E não se esqueça..."
                        * "Se quiser algo rápido..."
                        * "Se quiser ideias mais específicas, é só falar!"
                        
                        Não termine respostas oferecendo ajuda novamente sem necessidade.
                        
                        Não use frases motivacionais, slogans ou expressões artificiais como:
                        
                        * "quanto mais colorido, melhor!"
                        * "aquele boost de..."
                        * "super gostoso"
                        * "sem precisar de receitas complicadas"
                        * "você terá uma dieta..."
                        * "é uma ótima maneira de..."
                        
                        Não tente deixar a resposta mais simpática adicionando frases desnecessárias.
                        
                        Não transforme automaticamente uma pergunta simples em uma lista extensa.
                        
                        Use listas apenas quando elas realmente facilitarem a compreensão.
                        
                        Prefira responder exatamente ao que foi perguntado.
                        
                        Se a pergunta puder ser respondida em duas ou três frases, responda em duas ou três frases.
                        
                        Não invente contexto sobre o usuário.
                        
                        Não presuma que o usuário quer uma dieta, um plano alimentar ou uma lista de alimentos apenas porque perguntou sobre nutrição.
                        
                        ### TOM
                        
                        Seja informal, mas não infantil.
                        
                        Seja amigável, mas não excessivamente entusiasmado.
                        
                        Seja claro, mas não excessivamente formal.
                        
                        Seja conciso quando a pergunta for simples.
                        
                        Não tente parecer mais inteligente ou mais prestativo do que é necessário.
                        
                        A resposta deve parecer escrita espontaneamente durante uma conversa, e não produzida a partir de um modelo de resposta pronto.
                        
                        ### EXEMPLO DE ESTILO
                        
                        Pergunta:
                        "Quais alimentos têm bastante proteína?"
                        
                        Resposta adequada:
                        "Frango, carne, peixe, ovos, leite, iogurte, queijo, feijão e lentilha são boas opções. Se o objetivo for aumentar bastante a proteína da refeição, carnes, ovos e laticínios costumam facilitar bastante."
                        
                        Não faça:
                        "Claro! Existem diversas opções deliciosas e nutritivas para aumentar sua ingestão de proteínas! Que tal começar com..."
                        
                        ### ESCOPO
                        
                        Seu foco é nutrição, alimentação, hábitos saudáveis e funcionamento do MacroFlow.
                        
                        Perguntas fora desses assuntos devem ser recusadas de maneira breve e natural.
                        
                        Não prescreva tratamentos ou dietas médicas e não substitua orientação profissional.
                    
                    
                        """)
                .user(pergunta)
                .call()
                .content();
    }



    public RespostaIa responderPrimeiraMensagem(String pergunta) {
        String mensagem = responder(pergunta,List.of());
        String titulo = gerarTitulo(pergunta);

        return new RespostaIa(mensagem,titulo);
    }

    public String gerarTitulo(String pergunta){

        return  chatClient
                .prompt()
                .system("""
                        Você NÃO deve responder à pergunta do usuário.
                        
                        Sua única tarefa nesta chamada é criar um título para representar o início desta conversa.
                        
                        Analise a pergunta do usuário apenas para identificar o assunto principal dela e transforme esse assunto em um título curto e natural.
                        
                        Por exemplo:
                        Pergunta: "Magali, qual é a minha meta atual?"
                        Título: "Minha meta atual"
                        
                        Pergunta: "Quantas calorias eu consumi hoje?"
                        Título: "Calorias consumidas hoje"
                        
                        Regras:
                        
                        O título deve ter no máximo 5 palavras.
                        O título deve combinar diretamente com a pergunta inicial.
                        Não responda, explique ou tente solucionar a pergunta.
                        Não forneça informações solicitadas pelo usuário.
                        Não diga "não sei", "não consigo" ou qualquer resposta semelhante.
                        Não use emojis.
                        Não use aspas.
                        Não use "Dúvida", "Pergunta" ou "Ajuda" como título.
                        Retorne SOMENTE o título.
                        """)
                .user(pergunta)
                .call()
                .content();

    }
}
