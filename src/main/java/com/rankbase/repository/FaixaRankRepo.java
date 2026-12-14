package com.rankbase.repository;

import com.rankbase.domain.FaixaRank;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FaixaRankRepo extends JpaRepository<FaixaRank, Long> {
    List<FaixaRank> findByLigaIdOrderByOrdemAsc(Long ligaId);
}
