package com.rankbase.repository;

import com.rankbase.domain.Liga;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LigaRepo extends JpaRepository<Liga, Long> {
    Optional<Liga> findByApiKeyExterna(String apiKey);
}
