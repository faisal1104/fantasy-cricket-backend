package com.fantasy.league.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SquadRequestDto {
    @NotNull
    private Long userId;

    @NotNull
    private List<Long> playerIds;

    private Long captainId;
}

