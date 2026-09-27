package com.tcc.macroflow.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ramo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "conversa_id", nullable = false)
    private Conversa conversa;

    @ManyToOne
    @JoinColumn(name = "primeira_mensagem_id",nullable = false)
    private AssistenteVirtual primeiraMensagem;

    @ManyToOne
    @JoinColumn(name = "ultima_mensagem_id",nullable = false)
    private AssistenteVirtual ultimaMensagem;

    @ManyToOne
    @JoinColumn(name = "ramo_pai_id")
    private Ramo ramoPai;

}
