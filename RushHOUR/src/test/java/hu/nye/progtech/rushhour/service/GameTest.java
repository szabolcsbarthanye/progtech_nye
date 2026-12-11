package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.rushhour.commands.CommandHandler;
import hu.nye.progtech.rushhour.commands.CommandResult;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.persistence.BoardFileHandler;
import hu.nye.progtech.rushhour.persistence.HighScore;
import hu.nye.progtech.rushhour.persistence.JdbcHighScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleRenderer;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameTest {

    @Mock
    private DefaultBoardFactory defaultBoardFactory;

    @Mock
    private BoardUpdater boardUpdater;

    @Mock
    private WinChecker winChecker;

    @Mock
    private AiMoveGenerator aiMoveGenerator;

    @Mock
    private BoardFileHandler boardFileHandler;

    @Mock
    private JdbcHighScoreRepository highScoreRepository;

    @Mock
    private CommandHandler commandHandler;

    private Board board;
    private Board afterHumanBoard;
    private Board finalBoard;
    private ByteArrayOutputStream outputBuffer;

    @BeforeEach
    void setUp() {
        board = new Board(
                4,
                4,
                new Position(1, 3),
                new Position(2, 0),
                List.of(
                        new Vehicle('A', new Position(1, 0), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(2, 2), 2, Orientation.HORIZONTAL)));
        afterHumanBoard = new Board(
                4,
                4,
                new Position(1, 3),
                new Position(2, 0),
                List.of(
                        new Vehicle('A', new Position(1, 1), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(2, 2), 2, Orientation.HORIZONTAL)));
        finalBoard = new Board(
                4,
                4,
                new Position(1, 3),
                new Position(2, 0),
                List.of(
                        new Vehicle('A', new Position(1, 2), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(2, 1), 2, Orientation.HORIZONTAL)));
        outputBuffer = new ByteArrayOutputStream();
    }

    @Test
    void shouldPlayHumanAndAiTurnsUntilHumanWinsAndRecordScore() {
        Move aiMove = new Move('B', Direction.LEFT, 1);
        GameState afterHumanState = new GameState(afterHumanBoard, "Szabi", PlayerType.AI);
        when(defaultBoardFactory.createDefaultBoard()).thenReturn(board);
        when(winChecker.findWinner(board)).thenReturn(Optional.empty());
        when(commandHandler.handle(any(GameState.class), eq("A right 1")))
                .thenReturn(new CommandResult(afterHumanState, false));
        when(winChecker.findWinner(afterHumanBoard)).thenReturn(Optional.empty());
        when(aiMoveGenerator.selectMove(afterHumanBoard)).thenReturn(Optional.of(aiMove));
        when(boardUpdater.applyMove(afterHumanBoard, aiMove)).thenReturn(finalBoard);
        when(winChecker.findWinner(finalBoard)).thenReturn(Optional.of(PlayerType.HUMAN));
        when(highScoreRepository.findAllOrderedByWinsDesc())
                .thenReturn(List.of(new HighScore("Szabi", 1)));

        Game game = createGame("Szabi\nA right 1\n", null);
        game.start();

        verify(highScoreRepository).recordWin("Szabi");
        assertTrue(outputBuffer.toString(StandardCharsets.UTF_8).contains("Winner: Szabi!"));
    }

    @Test
    void shouldExitWhenCommandResultSignalsExit() {
        GameState initialState = new GameState(board, "Player", PlayerType.HUMAN);
        when(defaultBoardFactory.createDefaultBoard()).thenReturn(board);
        when(winChecker.findWinner(board)).thenReturn(Optional.empty());
        when(commandHandler.handle(initialState, "exit"))
                .thenReturn(new CommandResult(initialState, true));

        Game game = createGame("\nexit\n", null);
        game.start();

        verify(commandHandler).handle(initialState, "exit");
    }

    @Test
    void shouldLoadInitialBoardFromExistingFile(@TempDir Path tempDir) throws IOException {
        Path startFile = tempDir.resolve("start.txt");
        Files.writeString(startFile, "dummy");
        GameState initialState = new GameState(board, "Szabi", PlayerType.HUMAN);
        when(boardFileHandler.loadBoard(startFile)).thenReturn(board);
        when(winChecker.findWinner(board)).thenReturn(Optional.empty());
        when(commandHandler.handle(initialState, "exit"))
                .thenReturn(new CommandResult(initialState, true));

        Game game = createGame("Szabi\nexit\n", startFile);
        game.start();

        verify(boardFileHandler).loadBoard(startFile);
        verify(defaultBoardFactory, never()).createDefaultBoard();
    }

    @Test
    void shouldEndInDrawWhenAiHasNoValidMoves() {
        GameState afterHumanState = new GameState(afterHumanBoard, "Szabi", PlayerType.AI);
        when(defaultBoardFactory.createDefaultBoard()).thenReturn(board);
        when(winChecker.findWinner(board)).thenReturn(Optional.empty());
        when(commandHandler.handle(any(GameState.class), eq("A right 1")))
                .thenReturn(new CommandResult(afterHumanState, false));
        when(winChecker.findWinner(afterHumanBoard)).thenReturn(Optional.empty());
        when(aiMoveGenerator.selectMove(afterHumanBoard)).thenReturn(Optional.empty());

        Game game = createGame("Szabi\nA right 1\n", null);
        game.start();

        assertTrue(outputBuffer.toString(StandardCharsets.UTF_8).contains("Game ended in a draw."));
    }

    @Test
    void shouldRecordAiWinWhenAiReachesExit() {
        Move aiMove = new Move('B', Direction.LEFT, 1);
        GameState afterHumanState = new GameState(afterHumanBoard, "Szabi", PlayerType.AI);
        when(defaultBoardFactory.createDefaultBoard()).thenReturn(board);
        when(winChecker.findWinner(board)).thenReturn(Optional.empty());
        when(commandHandler.handle(any(GameState.class), eq("A right 1")))
                .thenReturn(new CommandResult(afterHumanState, false));
        when(winChecker.findWinner(afterHumanBoard)).thenReturn(Optional.empty());
        when(aiMoveGenerator.selectMove(afterHumanBoard)).thenReturn(Optional.of(aiMove));
        when(boardUpdater.applyMove(afterHumanBoard, aiMove)).thenReturn(finalBoard);
        when(winChecker.findWinner(finalBoard)).thenReturn(Optional.of(PlayerType.AI));
        when(highScoreRepository.findAllOrderedByWinsDesc())
                .thenReturn(List.of(new HighScore("AI", 1)));

        Game game = createGame("Szabi\nA right 1\n", null);
        game.start();

        verify(highScoreRepository).recordWin("AI");
        assertTrue(outputBuffer.toString(StandardCharsets.UTF_8).contains("Winner: AI!"));
    }

    private Game createGame(String input, Path initialBoardPath) {
        BufferedReader reader = new BufferedReader(new StringReader(input));
        PrintStream printStream = new PrintStream(outputBuffer, true, StandardCharsets.UTF_8);
        return new Game(
                defaultBoardFactory,
                boardUpdater,
                winChecker,
                aiMoveGenerator,
                boardFileHandler,
                highScoreRepository,
                new ConsoleRenderer(),
                commandHandler,
                reader,
                printStream,
                initialBoardPath);
    }
}