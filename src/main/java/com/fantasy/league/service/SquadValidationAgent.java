package com.fantasy.league.service;

import com.fantasy.league.dto.SquadRequestDto;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SquadValidationAgent {

  private static final int MIN_SQUAD_SIZE = 3;
  private static final int MAX_SQUAD_SIZE = 5;

  public ValidationResult validate(SquadRequestDto request) {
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

    return new ValidationResult(errors.isEmpty(), errors);
  }

  public record ValidationResult(boolean valid, List<String> errors) {}
}
