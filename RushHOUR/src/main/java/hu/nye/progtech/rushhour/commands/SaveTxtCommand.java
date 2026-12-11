package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.persistence.BoardFileHandler;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Objects;

public class SaveTxtCommand implements Command {

    private static final String DEFAULT_FILE = "board.txt";

    private final BoardFileHandler boardFileHandler;
    private final PrintStream out;
    public SaveTxtCommand(BoardFileHandler boardFileHandler, PrintStream out) {
        this.boardFileHandler = Objects.requireNonNull(boardFileHandler);
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public boolean canProcess(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }
        String[] tokens = input.trim().split("\\s+");
        return "savetxt".equalsIgnoreCase(tokens[0]);
    }

    @Override
    public CommandResult process(GameState state, String input) {
        String[] tokens = input.trim().split("\\s+");
        Path path = Path.of(tokens.length > 1 ? tokens[1] : DEFAULT_FILE);
        try {
            boardFileHandler.saveBoard(state.board(), path);
            out.println("Board saved to " + path);
        } catch (IOException e) {
            out.println("Failed to save board: " + e.getMessage());
        }
        return new CommandResult(state, false);
    }
}