package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;

public interface Command {
    boolean canProcess(String input);

    CommandResult process(GameState state, String input);
}

