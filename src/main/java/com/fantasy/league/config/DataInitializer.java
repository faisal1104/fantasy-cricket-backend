package com.fantasy.league.config;

import com.fantasy.league.model.Player;
import com.fantasy.league.model.PlayerRole;
import com.fantasy.league.repository.PlayerRepository;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final PlayerRepository playerRepository;

    @Override
    public void run(String... args) {
        if (playerRepository.count() > 0) {
            return; // Avoid duplicate seeding when not using create-drop.
        }

        List<Player> players = List.of(
            new Player("Virat Kohli", PlayerRole.BATSMAN),
                new Player("Shubman Gill", PlayerRole.BATSMAN),
            new Player("Steve Smith", PlayerRole.BATSMAN),
            new Player("Joe Root", PlayerRole.BATSMAN),
            new Player("Jos Butler", PlayerRole.BATSMAN),
            new Player("Rohit Sharma", PlayerRole.BATSMAN),
            new Player("Nazmul Hossain Shanto", PlayerRole.BATSMAN),
            new Player("Tanzid Tamim", PlayerRole.BATSMAN),
            new Player("Mushfiqur Rahim", PlayerRole.BATSMAN),

            new Player("Jasprit Bumrah", PlayerRole.BOWLER),
            new Player("Taskin Ahmed", PlayerRole.BOWLER),
            new Player("Nahid Rana", PlayerRole.BOWLER),
            new Player("Sheik Mahadi", PlayerRole.BOWLER),
            new Player("Nasum Ahmed", PlayerRole.BOWLER),
            new Player("Abrar Ahmed", PlayerRole.BOWLER),
            new Player("Shahin Shah Afridi", PlayerRole.BOWLER),
            new Player("Mustafijur Rahman", PlayerRole.BOWLER),
            new Player("Mohammed Shami", PlayerRole.BOWLER),

            new Player("KL Rahul", PlayerRole.WICKET_KEEPER),
            new Player("Liton Kumar", PlayerRole.WICKET_KEEPER),
            new Player("Md Rizwan", PlayerRole.WICKET_KEEPER),

            new Player("Ravindra Jadeja", PlayerRole.ALL_ROUNDER),
            new Player("Mehidi Hasan Miraz", PlayerRole.ALL_ROUNDER),
            new Player("Axar Patel", PlayerRole.ALL_ROUNDER),
            new Player("Hardik Pandya", PlayerRole.ALL_ROUNDER)
        );

        playerRepository.saveAll(players);
    }
}

