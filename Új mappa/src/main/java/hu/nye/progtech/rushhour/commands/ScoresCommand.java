package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.persistence.JdbcHighScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleRenderer;
import java.io.PrintStream;
import java.util.Objects;

public class ScoresCommand implements Command {

    private final JdbcHighScoreRepository highScoreRepository;
    private final ConsoleRenderer renderer;
    private final PrintStream out;
    public ScoresCommand(
            JdbcHighScoreRepository highScoreRepository,
            ConsoleRenderer renderer,
            PrintStream out) {
        this.highScoreRepository = Objects.requireNonNull(highScoreRepository);
        this.renderer = Objects.requireNonNull(renderer);
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public boolean canProcess(String input) {
        return input != null && "scores".equalsIgnoreCase(input.trim());
    }

    @Override
    public CommandResult process(GameState state, String input) {
        out.println(renderer.renderHighScores(highScoreRepository.findAllOrderedByWinsDesc()));
        return new CommandResult(state, false);
    }
}