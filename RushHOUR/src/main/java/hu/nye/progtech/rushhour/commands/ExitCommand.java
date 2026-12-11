package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;
import java.io.PrintStream;
import java.util.Objects;

public class ExitCommand implements Command{
    private final PrintStream out;

    public ExitCommand(PrintStream out) {
        this.out = Objects.requireNonNull(out, "Output stream must not be null");
    }

    @Override
    public boolean canProcess(String input) {
        if (input == null) {
            return false;
        }
        String trimmed = input.trim();
        return "exit".equalsIgnoreCase(trimmed) || "quit".equalsIgnoreCase(trimmed);
    }

    @Override
    public CommandResult process(GameState state, String input) {
        out.println("Goodbye!");
        return new CommandResult(state, true);
    }
}

