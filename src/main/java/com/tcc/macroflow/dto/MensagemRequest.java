package com.tcc.macroflow.dto;

public record MensagemRequest(Long conversaId,
                              Long mensagemPaiId,
                              String mensagem) {}
