package com.fantasy.league.repository;

import com.fantasy.league.model.Squad;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SquadRepository extends JpaRepository<Squad, Long> {
    Optional<Squad> findByUserId(Long userId);
}

