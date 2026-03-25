package com.fantasy.league.repository;

import com.fantasy.league.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> {}

