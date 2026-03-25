package com.fantasy.league.service;

import com.fantasy.league.dto.SquadRequestDto;
import com.fantasy.league.model.Player;
import com.fantasy.league.model.PlayerRole;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SquadValidationAgent {

  // Rules:
  // - at least 1 player from each role category (BATSMAN, WICKET_KEEPER, ALL_ROUNDER, BOWLER)
  // - wicket keeper can be max 1
  // - keep overall cap at 5 (3-5 previously, now min is 4)
  private static final int MIN_SQUAD_SIZE = 4;
  private static final int MAX_SQUAD_SIZE = 5;

  public ValidationResult validate(SquadRequestDto request, List<Player> players) {
    List<String> errors = new ArrayList<>();

    if (request == null) {
      return new ValidationResult(false, List.of("Squad request must not be null"));
    }

    List<Long> playerIds = request.getPlayerIds();
    if (playerIds == null) {
      errors.add("Squad must include player IDs");
      return new ValidationResult(false, errors);
    }

    if (playerIds.size() < MIN_SQUAD_SIZE) {
      errors.add("Squad must have at least " + MIN_SQUAD_SIZE + " players");
    }
    if (playerIds.size() > MAX_SQUAD_SIZE) {
      errors.add("Squad cannot have more than " + MAX_SQUAD_SIZE + " players");
    }

    Long captainId = request.getCaptainId();
    if (captainId == null) {
      errors.add("Squad must have a captain");
    } else if (!playerIds.contains(captainId)) {
      errors.add("Captain must be a member of the squad");
    }

    if (players == null) {
      errors.add("Players must be provided for squad validation");
      return new ValidationResult(errors.isEmpty(), errors);
    }

    long wicketKeeperCount =
        players.stream().filter((p) -> p.getRole() == PlayerRole.WICKET_KEEPER).count();
    long batterCount = players.stream().filter((p) -> p.getRole() == PlayerRole.BATSMAN).count();
    long allRounderCount =
        players.stream().filter((p) -> p.getRole() == PlayerRole.ALL_ROUNDER).count();
    long bowlerCount = players.stream().filter((p) -> p.getRole() == PlayerRole.BOWLER).count();

    if (wicketKeeperCount > 1) {
      errors.add("WK can be max 1");
    }

    if (batterCount < 1) {
      errors.add("Squad must include at least 1 batter");
    }
    if (wicketKeeperCount < 1) {
      errors.add("Squad must include at least 1 wicket keeper");
    }
    if (allRounderCount < 1) {
      errors.add("Squad must include at least 1 all rounder");
    }
    if (bowlerCount < 1) {
      errors.add("Squad must include at least 1 bowler");
    }

    return new ValidationResult(errors.isEmpty(), errors);
  }

  public record ValidationResult(boolean valid, List<String> errors) {}
}
