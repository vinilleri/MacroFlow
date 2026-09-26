package com.tcc.macroflow.repository;


import com.tcc.macroflow.model.Conversa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversaRepository extends JpaRepository<Conversa,Long> {

    List<Conversa> findAllByUsuarioId(Long id);

    Optional<Conversa> findByIdAndUsuarioId(Long id, Long usuarioId);
}
