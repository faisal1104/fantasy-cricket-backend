package com.fantasy.league.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "players")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Player {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PlayerRole role;

  public Player(String name, PlayerRole role) {
    this.name = name;
    this.role = role;
  }

  /**
   * Dummy fantasy points for UI display (not persisted).
   *
   * <p>For now this is deterministic based on player id so the UI stays stable.
   */
  public int getFantasyPoints() {
    if (this.id == null) return 0;
    return (int) ((this.id % 50) + 10);
  }
}
