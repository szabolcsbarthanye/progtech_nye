package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.persistence.BoardFileHandler;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Objects;

public class LoadTxtCommand implements Command {

    private static final String DEFAULT_FILE = "board.txt";

    private final BoardFileHandler boardFileHandler;
    private final PrintStream out;

    /**
     * Creates a text-load command.
     *
     * @param boardFileHandler board file handler
     * @param out console output stream
     */
    public LoadTxtCommand(BoardFileHandler boardFileHandler, PrintStream out) {
        this.boardFileHandler = Objects.requireNonNull(boardFileHandler);
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public boolean canProcess(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }
        String[] tokens = input.trim().split("\\s+");
        return "loadtxt".equalsIgnoreCase(tokens[0]);
    }

    @Override
    public CommandResult process(GameState state, String input) {
        String[] tokens = input.trim().split("\\s+");
        Path path = Path.of(tokens.length > 1 ? tokens[1] : DEFAULT_FILE);
        try {
            Board loaded = boardFileHandler.loadBoard(path);
            out.println("Board loaded from " + path);
            return new CommandResult(
                    new GameState(loaded, state.humanPlayerName(), PlayerType.HUMAN),
                    false);
        } catch (IOException e) {
            out.println("Failed to load board: " + e.getMessage());
            return new CommandResult(state, false);
        }
    }
}