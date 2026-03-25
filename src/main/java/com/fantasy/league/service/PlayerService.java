package com.fantasy.league.service;

import com.fantasy.league.exception.PlayerNotFoundException;
import com.fantasy.league.model.Player;
import com.fantasy.league.repository.PlayerRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerService {

  private final PlayerRepository playerRepository;

  @Transactional(readOnly = true)
  public List<Player> getAllPlayers() {
    return playerRepository.findAll();
  }

  @Transactional(readOnly = true)
  public Player getPlayerById(Long id) {
    return playerRepository.findById(id).orElseThrow(() -> new PlayerNotFoundException(id));
  }
}
