package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;
import java.util.Objects;

public record CommandResult(GameState nextState, boolean shouldExit) {
    public CommandResult {
        Objects.requireNonNull(nextState, "Next state must not be null");
    }
}

