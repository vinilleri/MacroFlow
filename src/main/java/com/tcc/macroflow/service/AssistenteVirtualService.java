package com.tcc.macroflow.service;

import com.tcc.macroflow.dto.*;


import com.tcc.macroflow.ia.service.MacroFlowIaService;
import com.tcc.macroflow.model.AssistenteVirtual;
import com.tcc.macroflow.model.Conversa;
import com.tcc.macroflow.model.Ramo;
import com.tcc.macroflow.repository.AssistenteVirtualRepository;
import com.tcc.macroflow.repository.ConversaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class AssistenteVirtualService {
    private final AssistenteVirtualRepository assistenteVirtualRepository;
    private final MacroFlowIaService macroFlowIaService;
    private final ConversaService conversaService;
    private final ConversaRepository conversaRepository;
    private final RamoService ramoService;
    public AssistenteVirtualService(AssistenteVirtualRepository assistenteVirtualRepository,
                                    MacroFlowIaService macroFlowIaService, ConversaService conversaService, ConversaRepository conversaRepository, RamoService ramoService) {
        this.assistenteVirtualRepository = assistenteVirtualRepository;
        this.macroFlowIaService = macroFlowIaService;
        this.conversaService = conversaService;
        this.conversaRepository = conversaRepository;
        this.ramoService = ramoService;
    }
    private AssistenteDTO transformarDto(AssistenteVirtual virtual, Integer total, Integer posicao, List<Long> ids){
        return new AssistenteDTO(virtual.getMensagemUsuario(), virtual.getMensagemIa(),posicao ,total,ids, virtual.getId());
    }

    public AssistenteVirtual buscarMensagem(Long id, Long conversaId){
        return   assistenteVirtualRepository.findByIdAndConversaId(id,conversaId).orElseThrow(
                () -> new RuntimeException("Erro ao achar a primeira mensagem")
        );
    }

    @Transactional
    public MensagemResponseDTO enviarMensagem(MensagemRequest mensagemRequest){
        AssistenteVirtual assistenteVirtual = new AssistenteVirtual();
        assistenteVirtual.setMensagemUsuario(mensagemRequest.mensagem());
        Conversa conversa;
        if(mensagemRequest.conversaId() == null){
             conversa = conversaService.criarConversa();
            RespostaIa resposta = macroFlowIaService.responderPrimeiraMensagem(mensagemRequest.mensagem());
            assistenteVirtual.setMensagemIa(resposta.getMensagem());
            assistenteVirtual.setDataHora(LocalDateTime.now());
            conversa.setTitulo(resposta.getTitulo());
            conversaRepository.save(conversa);
            assistenteVirtual.setConversa(conversa);
            assistenteVirtualRepository.save(assistenteVirtual);
            RamoRequestDTO novoRamo = new RamoRequestDTO(conversa.getId(), assistenteVirtual.getId(), assistenteVirtual.getId(), null);
            ramoService.criarRamo(novoRamo);
        }
        else {
             conversa = conversaService.findConversa(mensagemRequest.conversaId());

         AssistenteVirtual mensagemPai =  assistenteVirtualRepository.findByIdAndConversaId(
                    mensagemRequest.mensagemPaiId(), conversa.getId()
            ).orElseThrow(() ->
                    new RuntimeException("Mensagem pai não encontrada")
            );
             Ramo anterior = ramoService.buscarRamoMensagem(mensagemPai,conversa.getId());

            List<AssistenteVirtual> historico =
                    reconstruirRamificacao(
                            anterior.getUltimaMensagem().getId(),
                            conversa.getId()
                    );
            String resposta = macroFlowIaService.responder(mensagemRequest.mensagem(),historico, conversa);
            assistenteVirtual.setMensagemIa(resposta);
            assistenteVirtual.setDataHora(LocalDateTime.now());
            assistenteVirtual.setConversa(conversa);
            assistenteVirtual.setMensagemPai(mensagemPai);
            assistenteVirtualRepository.save(assistenteVirtual);
            Ramo ramo = ramoService.buscarRamoMensagem(assistenteVirtual, conversa.getId());
           ramoService.atualizarUltimaMensagem(assistenteVirtual, ramo.getId());
        }
        return new MensagemResponseDTO(assistenteVirtual.getId(), conversa.getId(), assistenteVirtual.getMensagemIa());
    }

public List<AssistenteDTO> listarMensagens(Long conversaId, Long mensagemId) {
    Conversa conversa =
            conversaService.findConversa(conversaId);
    AssistenteVirtual mensagem = buscarMensagem(mensagemId,conversaId);
    Ramo ramo = ramoService.buscarRamoMensagem(mensagem, conversaId);
    List<AssistenteVirtual> lista = reconstruirRamificacao(ramo.getUltimaMensagem().getId(), conversa.getId());

    int total;
    int posicao;
    List<AssistenteVirtual> listaIrmao;
    List<AssistenteDTO> resultado = new ArrayList<>();
    List<Long> listaIdIrmao;
    for(AssistenteVirtual atual:lista){
        if(atual.getMensagemPai() == null){
            listaIrmao = assistenteVirtualRepository
                    .findAllByConversaIdAndMensagemPaiIsNullOrderByDataHoraAsc(conversaId);
        }
        else {
            AssistenteVirtual mensagemPai = atual.getMensagemPai();
            listaIrmao = assistenteVirtualRepository.findAllByMensagemPaiIdOrderByDataHoraAsc(mensagemPai.getId());
        }
        listaIdIrmao = listaIrmao.stream()
                .map(AssistenteVirtual::getId)
                .toList();
        total = listaIrmao.size();
        posicao = listaIrmao.indexOf(atual) + 1;
        resultado.add(transformarDto(atual,total,posicao,listaIdIrmao));
    }

    return resultado;
}
    @Transactional
    public MensagemResponseDTO editarMensagem(Long id, Long conversaId, String mensagem){

        AssistenteVirtual assistenteVirtual = assistenteVirtualRepository.findByIdAndConversaId(id,
               conversaId).orElseThrow(
                () -> new RuntimeException("Erro ao achar mensagem")
        );

        AssistenteVirtual mensagemPai = assistenteVirtual.getMensagemPai();
        List<AssistenteVirtual> historico =
                reconstruirRamificacao(
                        id,
                        assistenteVirtual.getConversa().getId()
                );
        String resposta = macroFlowIaService.responder(mensagem, historico, assistenteVirtual.getConversa());

        AssistenteVirtual novaMensagem = new AssistenteVirtual();
        novaMensagem.setConversa(assistenteVirtual.getConversa());
        novaMensagem.setMensagemPai(mensagemPai);
        novaMensagem.setMensagemUsuario(mensagem);
        novaMensagem.setMensagemIa(resposta);
        novaMensagem.setDataHora(LocalDateTime.now());

        assistenteVirtualRepository.save(novaMensagem);

        Ramo ramoPai;

        if (mensagemPai == null) {
            ramoPai = ramoService.buscarRamoMensagem(
                    assistenteVirtual,
                    assistenteVirtual.getConversa().getId()
            );
        } else {
            ramoPai = ramoService.buscarRamoMensagem(
                    novaMensagem,
                    novaMensagem.getConversa().getId()
            );
        }
        RamoRequestDTO novoRamo = new RamoRequestDTO(novaMensagem.getConversa().getId(),
                novaMensagem.getId(), novaMensagem.getId(), ramoPai.getId());
        ramoService.criarRamo(novoRamo);

        return new MensagemResponseDTO(
                novaMensagem.getId(),
                novaMensagem.getConversa().getId(),
                novaMensagem.getMensagemIa()
        );

    }

    public Long voltarIdDaUltimaMensagem(Long conversaId, Long mensagemId) {
        return ramoService.voltarIdDaUltimaMensagem(conversaId,mensagemId);
    }
    public Long voltarIdDaPrimeiraMensagem(Long conversaId) {
        return ramoService.voltarIdMensagemInicial(conversaId);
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
