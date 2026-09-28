package com.tcc.macroflow.repository;

import com.tcc.macroflow.model.Ramo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RamoRepository extends JpaRepository<Ramo,Long> {
    Optional<Ramo> findByPrimeiraMensagemId(Long id);
    Optional<Ramo> findFirstByConversaIdOrderByPrimeiraMensagemDataHoraDesc(Long conversaId);
    List<Ramo> findAllByConversaId(Long id);

    Optional<Ramo> findByRamoPaiIdAndPrimeiraMensagemId(Long idPai, Long primeiraMensagemId);
}
