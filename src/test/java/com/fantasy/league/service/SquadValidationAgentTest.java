package com.fantasy.league.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fantasy.league.dto.SquadRequestDto;
import java.util.List;
import org.junit.jupiter.api.Test;

class SquadValidationAgentTest {

  private final SquadValidationAgent agent = new SquadValidationAgent();

  @Test
  void validate_shouldReject_whenFewerThanMinPlayers() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L));
    dto.setCaptainId(1L);
    SquadValidationAgent.ValidationResult result = agent.validate(dto);

    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("Squad must have at least 3 players");
  }

  @Test
  void validate_shouldReject_whenMoreThanMaxPlayers() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L, 4L, 5L, 6L));
    dto.setCaptainId(1L);
    SquadValidationAgent.ValidationResult result = agent.validate(dto);

    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("Squad cannot have more than 5 players");
  }

  @Test
  void validate_shouldReject_whenCaptainMissing() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L));
    dto.setCaptainId(null);
    SquadValidationAgent.ValidationResult result = agent.validate(dto);

    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("Squad must have a captain");
  }

  @Test
  void validate_shouldAccept_whenValidSquad() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L));
    dto.setCaptainId(2L);
    SquadValidationAgent.ValidationResult result = agent.validate(dto);

    assertThat(result.valid()).isTrue();
    assertThat(result.errors()).isEmpty();
  }

  @Test
  void validate_shouldReject_whenCaptainNotInSquad() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L));
    dto.setCaptainId(99L);
    SquadValidationAgent.ValidationResult result = agent.validate(dto);

    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("Captain must be a member of the squad");
  }
}
