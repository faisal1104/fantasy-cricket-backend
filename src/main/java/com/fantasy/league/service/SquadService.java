package com.fantasy.league.service;

import com.fantasy.league.dto.SquadRequestDto;
import com.fantasy.league.exception.SquadInvalidException;
import com.fantasy.league.exception.SquadNotFoundException;
import com.fantasy.league.model.Player;
import com.fantasy.league.model.Squad;
import com.fantasy.league.repository.PlayerRepository;
import com.fantasy.league.repository.SquadRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SquadService {
  private final SquadRepository squadRepository;
  private final PlayerRepository playerRepository;
  private final SquadValidationAgent validationAgent;

  @Transactional
  public Squad saveSquad(SquadRequestDto dto) {
    List<Long> requestedIds = dto.getPlayerIds();
    List<Player> players = playerRepository.findAllById(requestedIds);
    if (players.size() != requestedIds.size()) {
      throw new SquadInvalidException(List.of("One or more player IDs are invalid"));
    }

    SquadValidationAgent.ValidationResult result = validationAgent.validate(dto, players);
    if (!result.valid()) {
      throw new SquadInvalidException(result.errors());
    }

    Squad squad =
        squadRepository
            .findByUserId(dto.getUserId())
            .orElseGet(() -> Squad.forUser(dto.getUserId()));

    squad.getPlayers().clear();
    squad.getPlayers().addAll(new ArrayList<>(players));
    squad.setCaptainId(dto.getCaptainId());

    return squadRepository.save(squad);
  }

  @Transactional(readOnly = true)
  public Optional<Squad> getSquadByUserId(Long userId) {
    return squadRepository.findByUserId(userId);
  }

  @Transactional
  public void deleteSquadByUserId(Long userId) {
    Squad squad =
        squadRepository.findByUserId(userId).orElseThrow(() -> new SquadNotFoundException(userId));
    squadRepository.delete(squad);
  }
}
