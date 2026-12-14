package com.rankbase.repository;

import com.rankbase.domain.*;
import com.rankbase.domain.Enums.StatusPartida;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface Repositorios {
    interface UsuarioRepo extends JpaRepository<Usuario, Long> {
        Optional<Usuario> findByEmail(String email);
    }

    interface EquipeRepo extends JpaRepository<Equipe, Long> {}

    interface LigaRepo extends JpaRepository<Liga, Long> {
        Optional<Liga> findByApiKeyExterna(String apiKey);
    }

    interface FaixaRankRepo extends JpaRepository<FaixaRank, Long> {
        List<FaixaRank> findByLigaIdOrderByOrdemAsc(Long ligaId);
    }

    interface InscricaoLigaRepo extends JpaRepository<InscricaoLiga, Long> {
        List<InscricaoLiga> findByLigaIdOrderByPontosDesc(Long ligaId);
        Optional<InscricaoLiga> findByLigaIdAndUsuarioId(Long ligaId, Long usuarioId);
        Optional<InscricaoLiga> findByLigaIdAndEquipeId(Long ligaId, Long equipeId);
    }

    interface PartidaRepo extends JpaRepository<Partida, Long> {
        List<Partida> findByLigaIdOrderByCriadoEmDesc(Long ligaId);
        List<Partida> findByLigaIdAndStatus(Long ligaId, StatusPartida status);
    }
}
