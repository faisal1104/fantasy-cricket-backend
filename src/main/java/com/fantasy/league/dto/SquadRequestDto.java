package com.fantasy.league.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

  @NotNull
  @Size(min = 1)
  private List<Long> playerIds;

  @NotNull private Long captainId;
}
