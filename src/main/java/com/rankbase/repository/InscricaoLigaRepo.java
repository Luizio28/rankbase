package com.rankbase.repository;

import com.rankbase.domain.InscricaoLiga;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InscricaoLigaRepo extends JpaRepository<InscricaoLiga, Long> {
    List<InscricaoLiga> findByLigaIdOrderByPontosDesc(Long ligaId);
    List<InscricaoLiga> findByUsuarioId(Long usuarioId);
    Optional<InscricaoLiga> findByLigaIdAndUsuarioId(Long ligaId, Long usuarioId);
    Optional<InscricaoLiga> findByLigaIdAndEquipeId(Long ligaId, Long equipeId);
}
