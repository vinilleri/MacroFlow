package com.tcc.macroflow.repository;

import com.tcc.macroflow.model.AssistenteVirtual;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AssistenteVirtualRepository extends JpaRepository<AssistenteVirtual,Long> {



    List<AssistenteVirtual> findAllByConversaIdOrderByDataHoraAsc(Long id);

    Optional<AssistenteVirtual> findByIdAndConversaId(Long id, Long conversaId);

    Optional<AssistenteVirtual> findFirstByConversaIdOrderByIdDesc(Long conversaId);
    List<AssistenteVirtual> findAllByMensagemPaiIdOrderByDataHoraAsc(Long id);

    List<AssistenteVirtual> findAllByConversaIdAndMensagemPaiIsNullOrderByDataHoraAsc(Long conversaId);
}
