package com.fantasy.league.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SquadRequestDto {
  @NotNull private Long userId;

  @NotNull private List<Long> playerIds;

  private Long captainId;
}
