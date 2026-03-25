package com.fantasy.league.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fantasy.league.dto.SquadRequestDto;
import com.fantasy.league.model.Player;
import com.fantasy.league.model.PlayerRole;
import java.util.List;
import org.junit.jupiter.api.Test;

class SquadValidationAgentTest {

  private final SquadValidationAgent agent = new SquadValidationAgent();

  private Player player(long id, PlayerRole role) {
    Player p = new Player("p" + id, role);
    p.setId(id);
    return p;
  }

  @Test
  void validate_shouldReject_whenFewerThanMinPlayers() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L));
    dto.setCaptainId(1L);
    List<Player> players = List.of(player(1L, PlayerRole.BATSMAN), player(2L, PlayerRole.BOWLER));
    SquadValidationAgent.ValidationResult result = agent.validate(dto, players);

    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("Squad must have at least 4 players");
  }

  @Test
  void validate_shouldReject_whenMoreThanMaxPlayers() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L, 4L, 5L, 6L));
    dto.setCaptainId(1L);
    List<Player> players =
        List.of(
            player(1L, PlayerRole.BATSMAN),
            player(2L, PlayerRole.BATSMAN),
            player(3L, PlayerRole.BATSMAN),
            player(4L, PlayerRole.BATSMAN),
            player(5L, PlayerRole.BATSMAN),
            player(6L, PlayerRole.BATSMAN));
    SquadValidationAgent.ValidationResult result = agent.validate(dto, players);

    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("Squad cannot have more than 5 players");
  }

  @Test
  void validate_shouldReject_whenCaptainMissing() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L));
    dto.setCaptainId(null);
    List<Player> players =
        List.of(
            player(1L, PlayerRole.BATSMAN),
            player(2L, PlayerRole.BOWLER),
            player(3L, PlayerRole.ALL_ROUNDER));
    SquadValidationAgent.ValidationResult result = agent.validate(dto, players);

    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("Squad must have a captain");
  }

  @Test
  void validate_shouldAccept_whenValidSquad() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L, 4L));
    dto.setCaptainId(2L);
    List<Player> players =
        List.of(
            player(1L, PlayerRole.BATSMAN),
            player(2L, PlayerRole.WICKET_KEEPER),
            player(3L, PlayerRole.ALL_ROUNDER),
            player(4L, PlayerRole.BOWLER));
    SquadValidationAgent.ValidationResult result = agent.validate(dto, players);

    assertThat(result.valid()).isTrue();
    assertThat(result.errors()).isEmpty();
  }

  @Test
  void validate_shouldReject_whenCaptainNotInSquad() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L, 4L));
    dto.setCaptainId(99L);
    List<Player> players =
        List.of(
            player(1L, PlayerRole.BATSMAN),
            player(2L, PlayerRole.WICKET_KEEPER),
            player(3L, PlayerRole.ALL_ROUNDER),
            player(4L, PlayerRole.BOWLER));
    SquadValidationAgent.ValidationResult result = agent.validate(dto, players);

    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("Captain must be a member of the squad");
  }

  @Test
  void validate_shouldReject_whenMoreThanOneWicketKeeper() {
    SquadRequestDto dto = new SquadRequestDto();
    dto.setUserId(1L);
    dto.setPlayerIds(List.of(1L, 2L, 3L, 4L));
    dto.setCaptainId(1L);

    List<Player> players =
        List.of(
            player(1L, PlayerRole.BATSMAN),
            player(2L, PlayerRole.WICKET_KEEPER),
            player(3L, PlayerRole.WICKET_KEEPER),
            player(4L, PlayerRole.BOWLER));

    SquadValidationAgent.ValidationResult result = agent.validate(dto, players);
    assertThat(result.valid()).isFalse();
    assertThat(result.errors()).contains("WK can be max 1");
  }
}
