package com.tcc.macroflow.service;


import com.tcc.macroflow.dto.ConversaDTO;
import com.tcc.macroflow.model.Conversa;
import com.tcc.macroflow.model.Usuario;
import com.tcc.macroflow.repository.ConversaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConversaService {

    private final ConversaRepository conversaRepository;
    private final AuthService authService;
    public ConversaService(ConversaRepository conversaRepository, AuthService authService) {
        this.conversaRepository = conversaRepository;
        this.authService = authService;
    }
    private ConversaDTO converterParaDTO(Conversa conversa){

        return new ConversaDTO(conversa.getId(),conversa.getTitulo(),conversa.getDataHora(),conversa.getDataAtualizacao());
    }
    @Transactional
    public Conversa  criarConversa(){
        Conversa conversa = new Conversa();

        conversa.setDataHora(LocalDateTime.now());
        conversa.setDataAtualizacao(LocalDateTime.now());
        conversa.setTitulo("titulo provisório");
        conversa.setUsuario(authService.getUsuario());

        conversaRepository.saveAndFlush(conversa);
        return conversa;
    }
    @Transactional
    public List<ConversaDTO> listarConversa(){
      List<Conversa> conversaList = conversaRepository.findAllByUsuarioId(authService.getUsuario().getId());
      return conversaList.stream()
              .map(this::converterParaDTO).toList();
    }
    @Transactional
    public void deletarConversa(Long id){
       Conversa conversa = findConversa(id);
       conversaRepository.delete(conversa);

    }

    public Conversa findConversa(Long id){

        return conversaRepository.findByIdAndUsuarioId(id,authService.getUsuario().getId()).orElseThrow(
                () -> new RuntimeException("Erro ao achar conversa")
        );
    }


    @Transactional
    public ConversaDTO editarTitulo(String titulo, Long id){
        Usuario usuario = authService.getUsuario();

        Conversa conversa = conversaRepository.findByIdAndUsuarioId(id,usuario.getId()).orElseThrow(
                () -> new RuntimeException("Erro ao achar conversa")
        );

        conversa.setTitulo(titulo);
        conversa.setDataAtualizacao(LocalDateTime.now());
        conversaRepository.saveAndFlush(conversa);
        return converterParaDTO(conversa);
    }

}
