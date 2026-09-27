package com.tcc.macroflow.controller;


import com.tcc.macroflow.dto.*;
import com.tcc.macroflow.service.AssistenteVirtualService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assistente-virtual")
@CrossOrigin("*")
public class AssistenteVirtualController {
    private final AssistenteVirtualService assistenteVirtualService;
    public AssistenteVirtualController(AssistenteVirtualService assistenteVirtualService) {
        this.assistenteVirtualService = assistenteVirtualService;
    }

    @PostMapping
    public ResponseEntity<?> enviarMensagem(@RequestBody MensagemRequest mensagemRequest){
        MensagemResponseDTO response = assistenteVirtualService.enviarMensagem(mensagemRequest);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{conversaId}/ultima-mensagem/{mensagemId}")
    public ResponseEntity<?> voltarIdDaUltimaMensagem(@PathVariable Long conversaId, @PathVariable Long mensagemId) {
    Long ultimaMensagem = assistenteVirtualService.voltarIdDaUltimaMensagem(conversaId, mensagemId);

        if(ultimaMensagem != null){
            return ResponseEntity.ok(ultimaMensagem);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }


    @GetMapping("/{conversaId}/mensagem-inicial")
    public ResponseEntity<?> voltarIdDaMensagemInicial(@PathVariable Long conversaId) {
        Long primeiraMensagem = assistenteVirtualService.voltarIdDaPrimeiraMensagem(conversaId);

        if(primeiraMensagem != null){
            return ResponseEntity.ok(primeiraMensagem);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }


    @GetMapping("/{conversaId}/{mensagemId}")
    public ResponseEntity<?> conversaAtual(
            @PathVariable Long conversaId,
            @PathVariable Long mensagemId
    ) {
        List<AssistenteDTO> response =
                assistenteVirtualService.listarMensagens(conversaId, mensagemId);

        return ResponseEntity.ok(response);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> editarMensagem(@PathVariable Long id, @RequestBody MensagemRequest mensagemRequest){
        try {
            MensagemResponseDTO resposta = assistenteVirtualService.editarMensagem(id, mensagemRequest.conversaId(), mensagemRequest.mensagem());
            return ResponseEntity.ok(resposta);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }



}
