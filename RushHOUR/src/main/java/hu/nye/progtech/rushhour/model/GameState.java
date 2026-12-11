package hu.nye.progtech.rushhour.model;

import java.util.Objects;


public record GameState(Board board, String humanPlayerName, PlayerType currentPlayer) {


    public GameState {
        Objects.requireNonNull(board, "Board must not be null");
        Objects.requireNonNull(humanPlayerName, "Player name must not be null");
        Objects.requireNonNull(currentPlayer, "Current player must not be null");
    }
}
