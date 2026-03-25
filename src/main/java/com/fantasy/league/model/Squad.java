package com.fantasy.league.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "squads")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Squad {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private Long userId;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(
      name = "squad_players",
      joinColumns = @JoinColumn(name = "squad_id"),
      inverseJoinColumns = @JoinColumn(name = "player_id"))
  private List<Player> players = new ArrayList<>();

  @Column(nullable = false)
  private Long captainId;

  public Squad(Long userId, List<Player> players, Long captainId) {
    this.userId = userId;
    this.players = new ArrayList<>(players);
    this.captainId = captainId;
  }

  public static Squad forUser(long userId) {
    Squad squad = new Squad();
    squad.setUserId(userId);
    return squad;
  }
}
