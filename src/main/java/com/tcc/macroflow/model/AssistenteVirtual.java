package com.tcc.macroflow.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssistenteVirtual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "conversa_id", nullable = false)
    private Conversa conversa;

    @ManyToOne
    @JoinColumn(name = "mensagem_pai_id")
    private AssistenteVirtual mensagemPai;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagemIa;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagemUsuario;

    @Column(nullable = false)
    private LocalDateTime dataHora;

}
