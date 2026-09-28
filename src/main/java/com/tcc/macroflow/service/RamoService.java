package com.tcc.macroflow.service;

import com.tcc.macroflow.dto.RamoRequestDTO;
import com.tcc.macroflow.model.AssistenteVirtual;
import com.tcc.macroflow.model.Conversa;
import com.tcc.macroflow.model.Ramo;
import com.tcc.macroflow.repository.AssistenteVirtualRepository;
import com.tcc.macroflow.repository.RamoRepository;
import org.springframework.stereotype.Service;


import java.util.Optional;

@Service
public class RamoService {
    private final RamoRepository ramoRepository;
    private final AssistenteVirtualRepository assistenteVirtualRepository;
    private final ConversaService conversaService;
    public RamoService(RamoRepository ramoRepository, AssistenteVirtualRepository assistenteVirtualRepository, ConversaService conversaService) {
        this.ramoRepository = ramoRepository;
        this.assistenteVirtualRepository = assistenteVirtualRepository;
        this.conversaService = conversaService;
    }
    public AssistenteVirtual buscarMensagem(Long id, Long conversaId){
        return   assistenteVirtualRepository.findByIdAndConversaId(id,conversaId).orElseThrow(
                () -> new RuntimeException("Erro ao achar a primeira mensagem")
        );
    }
    public void criarRamo(RamoRequestDTO ramoDTO){
        Ramo ramo = new Ramo();

        Conversa conversa = conversaService.findConversa(ramoDTO.getConversaid());
        ramo.setConversa(conversa);
        Ramo pai = null;
        if(ramoDTO.getRamoPai() !=null) {
            pai = ramoRepository.findById(ramoDTO.getRamoPai()).orElse(null);
        }
        ramo.setRamoPai(pai);
        AssistenteVirtual primeiraMensagem = buscarMensagem(ramoDTO.getPrimeiraMensagemId(), conversa.getId());
        AssistenteVirtual ultimaMensagem = buscarMensagem(ramoDTO.getUltimaMensagemId(), conversa.getId());
        ramo.setPrimeiraMensagem(primeiraMensagem);
        ramo.setUltimaMensagem(ultimaMensagem);

        ramoRepository.save(ramo);
    }

    public void atualizarUltimaMensagem(AssistenteVirtual ultimaMensage, Long ramoId){
        Ramo ramo = ramoRepository.findById(ramoId).orElseThrow(
                () -> new RuntimeException("Erro ao achar o ramo")
        );

        ramo.setUltimaMensagem(ultimaMensage);
        ramoRepository.save(ramo);
    }

    public Ramo buscarRamoMensagem(AssistenteVirtual assistenteVirtual, Long conversaId){

        AssistenteVirtual atual =  assistenteVirtualRepository.findByIdAndConversaId(assistenteVirtual.getId(),
                conversaId).orElseThrow(
                () -> new RuntimeException("Erro ao achar mensagem")
        );

        while(atual != null){
            Optional<Ramo> ramo =  ramoRepository.findByPrimeiraMensagemId(atual.getId());
            if (ramo.isPresent()) {
                return ramo.get();
            }
            atual = atual.getMensagemPai();
        }
        throw new RuntimeException("Erro ao achar o ramo");
    }

    public Long voltarIdDaUltimaMensagem(Long conversaId, Long mensagemId) {
        AssistenteVirtual assistenteVirtual = buscarMensagem(mensagemId,conversaId);
    Ramo ramo =  buscarRamoMensagem(assistenteVirtual,conversaId);
    Ramo atual;
        while(true){
        atual  = ramoRepository.findByRamoPaiIdAndPrimeiraMensagemId(ramo.getId(), ramo.getUltimaMensagem().getId()).orElse(null);
        if(atual == null){
            break;
        }
        ramo = atual;
    }

        return ramo.getUltimaMensagem().getId();
    }
    public Long voltarIdMensagemInicial(Long conversaId) {
        Ramo ramo =  ramoRepository.findFirstByConversaIdOrderByPrimeiraMensagemDataHoraDesc(conversaId).orElseThrow(
                () -> new RuntimeException("Erro ao achar ramo")
        );

        return ramo.getPrimeiraMensagem().getId();
    }

}
