package com.tcc.macroflow.controller;

import com.tcc.macroflow.dto.ConversaDTO;
import com.tcc.macroflow.service.ConversaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversas")
@CrossOrigin("*")
public class ConversaController {
   private final ConversaService conversaService;

    public ConversaController(ConversaService conversaService) {
        this.conversaService = conversaService;
    }

    @GetMapping
    public ResponseEntity<?> listarConversas(){

        List<ConversaDTO> lista = conversaService.listarConversa();

        return ResponseEntity.ok(lista);
    }


    @PatchMapping("/{id}")
    public  ResponseEntity<?> editarTituloConversa(@RequestParam String titulo, @PathVariable Long id){
        try{
            ConversaDTO conversa = conversaService.editarTitulo(titulo,id);

            return ResponseEntity.ok(conversa);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarConversa(@PathVariable Long id){

        try{
            conversaService.deletarConversa(id);

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }

    }
}
