package com.fantasy.league.controller;

import com.fantasy.league.dto.ApiResponse;
import com.fantasy.league.dto.SquadRequestDto;
import com.fantasy.league.exception.SquadNotFoundException;
import com.fantasy.league.model.Squad;
import com.fantasy.league.service.SquadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/squad")
public class SquadController {

  private final SquadService squadService;

  @PostMapping
  public ResponseEntity<ApiResponse<Long>> saveSquad(@Valid @RequestBody SquadRequestDto dto) {
    Squad squad = squadService.saveSquad(dto);
    return ResponseEntity.ok(new ApiResponse<>(squad.getId()));
  }

  @GetMapping("{userId}")
  public ResponseEntity<ApiResponse<Squad>> getSquad(@PathVariable Long userId) {
    Squad squad =
        squadService.getSquadByUserId(userId).orElseThrow(() -> new SquadNotFoundException(userId));
    return ResponseEntity.ok(new ApiResponse<>(squad));
  }

  @DeleteMapping("{userId}")
  public ResponseEntity<ApiResponse<Boolean>> deleteSquad(@PathVariable Long userId) {
    squadService.deleteSquadByUserId(userId);
    return ResponseEntity.ok(new ApiResponse<>(true));
  }
}
