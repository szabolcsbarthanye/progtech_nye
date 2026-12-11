package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;
import java.io.PrintStream;
import java.util.List;
import java.util.Objects;

public class CommandHandler {

    private final List<Command> commands;
    private final PrintStream out;

    public CommandHandler(List<Command> commands, PrintStream out) {
        this.commands = List.copyOf(Objects.requireNonNull(commands, "Commands must not be null"));
        this.out = Objects.requireNonNull(out, "Output stream must not be null");
    }

    public CommandResult handle(GameState state, String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            return new CommandResult(state, false);
        }
        String trimmed = rawInput.trim();
        for (Command command : commands) {
            if (command.canProcess(trimmed)) {
                return command.process(state, trimmed);
            }
        }
        out.println("Invalid command. Type 'help' to see available commands.");
        return new CommandResult(state, false);
    }
}