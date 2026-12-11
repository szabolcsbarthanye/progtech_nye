package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.commands.CommandHandler;
import hu.nye.progtech.rushhour.commands.CommandResult;
import hu.nye.progtech.rushhour.commands.HelpCommand;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.persistence.BoardFileHandler;
import hu.nye.progtech.rushhour.persistence.JdbcHighScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleRenderer;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Coordinates the main interactive Rush Hour game loop.
 */
public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);
    private static final String AI_PLAYER_NAME = "AI";

    private final DefaultBoardFactory defaultBoardFactory;
    private final BoardUpdater boardUpdater;
    private final WinChecker winChecker;
    private final AiMoveGenerator aiMoveGenerator;
    private final BoardFileHandler boardFileHandler;
    private final JdbcHighScoreRepository highScoreRepository;
    private final ConsoleRenderer renderer;
    private final CommandHandler commandHandler;
    private final BufferedReader in;
    private final PrintStream out;
    private final Path initialBoardPath;

    /**
     * Creates a game controller with all required dependencies injected.
     *
     * @param defaultBoardFactory factory for the fallback board
     * @param boardUpdater service that validates and applies moves
     * @param winChecker service that evaluates terminal states
     * @param aiMoveGenerator random move generator for the AI player
     * @param boardFileHandler text file loader for the initial board
     * @param highScoreRepository JDBC repository for player win counts
     * @param renderer console formatter
     * @param commandHandler dispatcher executing human player commands
     * @param in console input reader
     * @param out console output stream
     * @param initialBoardPath optional path to an initial board text file
     */
    public Game(
            DefaultBoardFactory defaultBoardFactory,
            BoardUpdater boardUpdater,
            WinChecker winChecker,
            AiMoveGenerator aiMoveGenerator,
            BoardFileHandler boardFileHandler,
            JdbcHighScoreRepository highScoreRepository,
            ConsoleRenderer renderer,
            CommandHandler commandHandler,
            BufferedReader in,
            PrintStream out,
            Path initialBoardPath) {
        this.defaultBoardFactory = Objects.requireNonNull(defaultBoardFactory);
        this.boardUpdater = Objects.requireNonNull(boardUpdater);
        this.winChecker = Objects.requireNonNull(winChecker);
        this.aiMoveGenerator = Objects.requireNonNull(aiMoveGenerator);
        this.boardFileHandler = Objects.requireNonNull(boardFileHandler);
        this.highScoreRepository = Objects.requireNonNull(highScoreRepository);
        this.renderer = Objects.requireNonNull(renderer);
        this.commandHandler = Objects.requireNonNull(commandHandler);
        this.in = Objects.requireNonNull(in);
        this.out = Objects.requireNonNull(out);
        this.initialBoardPath = initialBoardPath;
    }

    /**
     * Starts and runs the command-line Rush Hour game until completion or user exit.
     */
    public void start() {
        Board initialBoard = loadInitialBoard();
        out.println("=== RUSH HOUR NxM ===");
        out.print("Enter your name: ");
        String playerName = readPlayerName();
        GameState state = new GameState(initialBoard, playerName, PlayerType.HUMAN);

        out.println("Welcome, " + playerName + "! You control goal car A; AI controls goal car B.");
        out.println(HelpCommand.HELP_TEXT);

        while (true) {
            out.println();
            out.println(renderer.renderBoard(state.board()));

            Optional<PlayerType> winner = winChecker.findWinner(state.board());
            if (winner.isPresent()) {
                handleWin(winner.get(), state.humanPlayerName());
                return;
            }

            if (state.currentPlayer() == PlayerType.HUMAN) {
                out.print(state.humanPlayerName() + " > ");
                String line = readLineSafe();
                if (line == null) {
                    return;
                }
                CommandResult result = commandHandler.handle(state, line);
                if (result.shouldExit()) {
                    return;
                }
                state = result.nextState();
            } else {
                Optional<GameState> nextState = handleAiTurn(state);
                if (nextState.isEmpty()) {
                    out.println("No valid moves left on the board. Game ended in a draw.");
                    return;
                }
                state = nextState.get();
            }
        }
    }

    private Board loadInitialBoard() {
        if (initialBoardPath != null && Files.exists(initialBoardPath)) {
            try {
                out.println("Loaded initial board from " + initialBoardPath);
                return boardFileHandler.loadBoard(initialBoardPath);
            } catch (IOException e) {
                LOGGER.warn("Failed to load initial board from {}, using default board", initialBoardPath);
                out.println("Could not load " + initialBoardPath + ". Using default 6x12 board.");
            }
        }
        return defaultBoardFactory.createDefaultBoard();
    }

    private String readPlayerName() {
        String input = readLineSafe();
        if (input == null || input.isBlank()) {
            return "Player";
        }
        return input.trim();
    }

    private Optional<GameState> handleAiTurn(GameState state) {
        Optional<Move> aiMove = aiMoveGenerator.selectMove(state.board());
        if (aiMove.isEmpty()) {
            return Optional.empty();
        }
        Board updatedBoard = boardUpdater.applyMove(state.board(), aiMove.get());
        out.println("AI moved: " + formatMove(aiMove.get()));
        return Optional.of(new GameState(updatedBoard, state.humanPlayerName(), PlayerType.HUMAN));
    }

    private void handleWin(PlayerType winner, String humanPlayerName) {
        String winnerName = winner == PlayerType.HUMAN ? humanPlayerName : AI_PLAYER_NAME;
        out.println("Winner: " + winnerName + "!");
        highScoreRepository.recordWin(winnerName);
        out.println(renderer.renderHighScores(highScoreRepository.findAllOrderedByWinsDesc()));
    }

    private String formatMove(Move move) {
        return move.vehicleId() + " " + move.direction().name().toLowerCase(Locale.ROOT)
                + " " + move.steps();
    }

    private String readLineSafe() {
        try {
            return in.readLine();
        } catch (IOException e) {
            LOGGER.error("Failed to read console input", e);
            return null;
        }
    }
}