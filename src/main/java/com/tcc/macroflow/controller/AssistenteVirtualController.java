package com.tcc.macroflow.controller;


import com.tcc.macroflow.dto.AssistenteDTO;
import com.tcc.macroflow.dto.AssistenteRequest;
import com.tcc.macroflow.dto.MensagemRequest;
import com.tcc.macroflow.dto.PerguntaDTO;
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
        String response = assistenteVirtualService.enviarMensagem(mensagemRequest);
        return ResponseEntity.ok(response);
    }


    @GetMapping
    public  ResponseEntity<?> conversaAtual(@RequestParam Long conversaId, @RequestParam Long mensagemId){

        List<AssistenteDTO> response = assistenteVirtualService.listarMensagens(conversaId,mensagemId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editarMensagem(@PathVariable Long id, @RequestBody MensagemRequest mensagemRequest){
        try {
            String resposta = assistenteVirtualService.editarMensagem(id, mensagemRequest);
            return ResponseEntity.ok(resposta);
        } catch (Exception e) {
            return  ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }



}
