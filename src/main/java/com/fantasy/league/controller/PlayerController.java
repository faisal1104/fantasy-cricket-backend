package com.fantasy.league.controller;

import com.fantasy.league.dto.ApiResponse;
import com.fantasy.league.model.Player;
import com.fantasy.league.service.PlayerService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/players")
@RequiredArgsConstructor
public class PlayerController {
  private final PlayerService playerService;

  @GetMapping
  public ResponseEntity<ApiResponse<List<Player>>> getPlayers() {
    List<Player> players = playerService.getAllPlayers();
    return ResponseEntity.ok(new ApiResponse<>(players));
  }
}
