package com.tcc.macroflow.service;

import com.tcc.macroflow.dto.AssistenteDTO;

import com.tcc.macroflow.dto.MensagemRequest;
import com.tcc.macroflow.dto.RespostaIa;
import com.tcc.macroflow.ia.service.MacroFlowIaService;
import com.tcc.macroflow.model.AssistenteVirtual;
import com.tcc.macroflow.model.Conversa;
import com.tcc.macroflow.repository.AssistenteVirtualRepository;
import com.tcc.macroflow.repository.ConversaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
public class AssistenteVirtualService {
    private final AssistenteVirtualRepository assistenteVirtualRepository;
    private final MacroFlowIaService macroFlowIaService;
    private final ConversaService conversaService;
    private final ConversaRepository conversaRepository;
    public AssistenteVirtualService(AssistenteVirtualRepository assistenteVirtualRepository,
                                    MacroFlowIaService macroFlowIaService, ConversaService conversaService, ConversaRepository conversaRepository) {
        this.assistenteVirtualRepository = assistenteVirtualRepository;
        this.macroFlowIaService = macroFlowIaService;
        this.conversaService = conversaService;
        this.conversaRepository = conversaRepository;
    }
    private AssistenteDTO transformarDto(AssistenteVirtual virtual, Integer total, Integer posicao){
        return new AssistenteDTO(virtual.getMensagemUsuario(), virtual.getMensagemIa(),posicao ,total, virtual.getId());
    }

    @Transactional
    public String enviarMensagem(MensagemRequest mensagemRequest){

        AssistenteVirtual assistenteVirtual = new AssistenteVirtual();
        assistenteVirtual.setMensagemUsuario(mensagemRequest.mensagem());

        if(mensagemRequest.conversaId() == null){
            Conversa conversa = conversaService.criarConversa();
            RespostaIa resposta = macroFlowIaService.responderPrimeiraMensagem(mensagemRequest.mensagem());
            assistenteVirtual.setMensagemIa(resposta.getMensagem());
            assistenteVirtual.setDataHora(LocalDateTime.now());
            conversa.setTitulo(resposta.getTitulo());
            conversaRepository.save(conversa);
            assistenteVirtual.setConversa(conversa);
        }
        else {
            Conversa conversa = conversaService.findConversa(mensagemRequest.conversaId());
            List<AssistenteVirtual> historico =
                    reconstruirRamificacao(
                            mensagemRequest.mensagemPaiId(),
                            conversa.getId()
                    );
            String resposta = macroFlowIaService.responder(mensagemRequest.mensagem(),historico, conversa);
            assistenteVirtual.setMensagemIa(resposta);
            assistenteVirtual.setDataHora(LocalDateTime.now());
            assistenteVirtual.setConversa(conversa);
            assistenteVirtual.setMensagemPai(
                    assistenteVirtualRepository.findByIdAndConversaId(
                            mensagemRequest.mensagemPaiId(), conversa.getId()
                    ).orElseThrow(() ->
                            new RuntimeException("Mensagem pai não encontrada")
                    ));

        }
        assistenteVirtualRepository.save(assistenteVirtual);
        return assistenteVirtual.getMensagemIa();
    }

public List<AssistenteDTO> listarMensagens(Long conversaId, Long mensagemId) {
    Conversa conversa =
            conversaService.findConversa(conversaId);
    List<AssistenteVirtual> lista = reconstruirRamificacao(mensagemId,conversa.getId());

    int total = 0;
    int posicao = 0;
    List<AssistenteVirtual> listaIrmao;
    List<AssistenteDTO> resultado = new ArrayList<>();
    for(AssistenteVirtual atual:lista){
        if(atual.getMensagemPai() == null){
            total =1;
            posicao =1;
            resultado.add(transformarDto(atual,total,posicao));
        }
        else {
            AssistenteVirtual mensagemPai = atual.getMensagemPai();
            listaIrmao = assistenteVirtualRepository.findAllByMensagemPaiIdOrderByDataHoraAsc(mensagemPai.getId());
            total = listaIrmao.size();
            posicao = listaIrmao.indexOf(atual) + 1;
            resultado.add(transformarDto(atual,total,posicao));
        }
    }

    return resultado;
}
    @Transactional
    public String editarMensagem(Long id, MensagemRequest mensagemRequest){

        AssistenteVirtual assistenteVirtual = assistenteVirtualRepository.findByIdAndConversaId(id,
                mensagemRequest.conversaId()).orElseThrow(
                () -> new RuntimeException("Erro ao achar mensagem")
        );

        AssistenteVirtual mensagemPai = assistenteVirtual.getMensagemPai();
        List<AssistenteVirtual> historico =
                reconstruirRamificacao(
                        id,
                        assistenteVirtual.getConversa().getId()
                );
        String resposta = macroFlowIaService.responder(mensagemRequest.mensagem(), historico, assistenteVirtual.getConversa());

        AssistenteVirtual novaMensagem = new AssistenteVirtual();
        novaMensagem.setConversa(assistenteVirtual.getConversa());
        novaMensagem.setMensagemPai(mensagemPai);
        novaMensagem.setMensagemUsuario(mensagemRequest.mensagem());
        novaMensagem.setMensagemIa(resposta);
        novaMensagem.setDataHora(LocalDateTime.now());

        assistenteVirtualRepository.save(novaMensagem);
        return novaMensagem.getMensagemIa();

    }

    public List<AssistenteVirtual> reconstruirRamificacao(Long id, Long conversaId){
        AssistenteVirtual assistenteVirtual = assistenteVirtualRepository.findByIdAndConversaId(id,
                conversaId).orElseThrow(
                () -> new RuntimeException("Erro ao achar mensagem")
        );

        List<AssistenteVirtual> caminho = new ArrayList<>();
        AssistenteVirtual atual = assistenteVirtual;

        while(atual != null){
            caminho.add(atual);
            atual = atual.getMensagemPai();
        }

        Collections.reverse(caminho);
        return caminho;
    }

}
