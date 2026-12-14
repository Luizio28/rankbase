package com.rankbase.repository;

import com.rankbase.domain.Enums.StatusPartida;
import com.rankbase.domain.Partida;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PartidaRepo extends JpaRepository<Partida, Long> {
    List<Partida> findByLigaIdOrderByCriadoEmDesc(Long ligaId);
    List<Partida> findByLigaIdAndStatus(Long ligaId, StatusPartida status);
}
