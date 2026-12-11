package hu.nye.progtech.rushhour.persistence;

import java.util.Objects;

public record HighScore(String playerName, int wins) {
    public HighScore {
        Objects.requireNonNull(playerName, "Player name must not be null");
        if (wins < 0) {
            throw new IllegalArgumentException("Wins must not be negative");
        }
    }
}
