package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.service.BoardUpdater;
import hu.nye.progtech.rushhour.ui.InputParser;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class MoveCommand implements Command {

    private final InputParser inputParser;
    private final BoardUpdater boardUpdater;
    private final PrintStream out;

    public MoveCommand(InputParser inputParser, BoardUpdater boardUpdater, PrintStream out) {
        this.inputParser = Objects.requireNonNull(inputParser);
        this.boardUpdater = Objects.requireNonNull(boardUpdater);
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public boolean canProcess(String input) {
        return inputParser.parseMove(input).isPresent();
    }

    @Override
    public CommandResult process(GameState state, String input) {
        Optional<Move> parsedMove = inputParser.parseMove(input);
        if (parsedMove.isEmpty()) {
            out.println("Invalid command. Type 'help' to see available commands.");
            return new CommandResult(state, false);
        }
        Move move = parsedMove.get();
        try {
            Board updatedBoard = boardUpdater.applyMove(state.board(), move);
            out.println("Applied move: " + formatMove(move));
            return new CommandResult(
                    new GameState(updatedBoard, state.humanPlayerName(), PlayerType.AI),
                    false);
        } catch (IllegalArgumentException e) {
            out.println("Illegal move: " + e.getMessage());
            return new CommandResult(state, false);
        }
    }

    private String formatMove(Move move) {
        return move.vehicleId() + " " + move.direction().name().toLowerCase(Locale.ROOT)
                + " " + move.steps();
    }
}