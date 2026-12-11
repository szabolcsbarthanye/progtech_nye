package hu.nye.progtech.rushhour.commands;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import hu.nye.progtech.rushhour.persistence.XmlGameRepository;
import hu.nye.progtech.rushhour.service.BoardUpdater;
import hu.nye.progtech.rushhour.ui.ConsoleRenderer;
import hu.nye.progtech.rushhour.ui.InputParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CommandHandlerTest {

    @Mock
    private BoardUpdater boardUpdater;

    @Mock
    private BoardFileHandler boardFileHandler;

    @Mock
    private XmlGameRepository xmlGameRepository;

    @Mock
    private JdbcHighScoreRepository highScoreRepository;

    private ByteArrayOutputStream outputBuffer;
    private CommandHandler commandHandler;
    private Board board;
    private Board movedBoard;
    private GameState state;

    @BeforeEach
    void setUp() {
        outputBuffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outputBuffer, true, StandardCharsets.UTF_8);
        commandHandler = new CommandHandler(
                List.of(
                        new HelpCommand(out),
                        new ScoresCommand(highScoreRepository, new ConsoleRenderer(), out),
                        new SaveTxtCommand(boardFileHandler, out),
                        new LoadTxtCommand(boardFileHandler, out),
                        new SaveXmlCommand(xmlGameRepository, out),
                        new LoadXmlCommand(xmlGameRepository, out),
                        new ExitCommand(out),
                        new MoveCommand(new InputParser(), boardUpdater, out)),
                out);
        board = new Board(
                4,
                4,
                new Position(1, 3),
                new Position(2, 0),
                List.of(new Vehicle('A', new Position(1, 0), 2, Orientation.HORIZONTAL)));
        movedBoard = new Board(
                4,
                4,
                new Position(1, 3),
                new Position(2, 0),
                List.of(new Vehicle('A', new Position(1, 1), 2, Orientation.HORIZONTAL)));
        state = new GameState(board, "Szabi", PlayerType.HUMAN);
    }

    @Test
    void shouldExecuteValidMoveAndSwitchTurnToAi() {
        Move move = new Move('A', Direction.RIGHT, 1);
        when(boardUpdater.applyMove(board, move)).thenReturn(movedBoard);

        CommandResult result = commandHandler.handle(state, "A right 1");

        assertFalse(result.shouldExit());
        assertEquals(movedBoard, result.nextState().board());
        assertEquals(PlayerType.AI, result.nextState().currentPlayer());
    }

    @Test
    void shouldKeepStateWhenMoveIsIllegal() {
        when(boardUpdater.applyMove(board, new Move('A', Direction.UP, 1)))
                .thenThrow(new IllegalArgumentException("Blocked"));

        CommandResult result = commandHandler.handle(state, "A up 1");

        assertEquals(state, result.nextState());
        assertTrue(console().contains("Illegal move: Blocked"));
    }

    @Test
    void shouldSaveAndLoadTextBoards() throws IOException {
        when(boardFileHandler.loadBoard(Path.of("custom.txt"))).thenReturn(movedBoard);

        commandHandler.handle(state, "savetxt custom.txt");
        CommandResult loaded = commandHandler.handle(state, "loadtxt custom.txt");

        verify(boardFileHandler).saveBoard(board, Path.of("custom.txt"));
        assertEquals(movedBoard, loaded.nextState().board());
        assertEquals(PlayerType.HUMAN, loaded.nextState().currentPlayer());
    }

    @Test
    void shouldSaveAndLoadXmlGameStates() throws IOException {
        GameState loadedState = new GameState(movedBoard, "Loaded", PlayerType.HUMAN);
        when(xmlGameRepository.loadGameState(Path.of("savegame.xml"))).thenReturn(loadedState);

        commandHandler.handle(state, "savexml");
        CommandResult loaded = commandHandler.handle(state, "loadxml");

        verify(xmlGameRepository).saveGameState(state, Path.of("savegame.xml"));
        assertEquals(loadedState, loaded.nextState());
    }

    @Test
    void shouldHandlePersistenceErrorsWithoutCrashing() throws IOException {
        doThrow(new IOException("disk full")).when(boardFileHandler).saveBoard(any(), any());
        when(boardFileHandler.loadBoard(any())).thenThrow(new IOException("missing"));
        doThrow(new IOException("xml write")).when(xmlGameRepository).saveGameState(any(), any());
        when(xmlGameRepository.loadGameState(any())).thenThrow(new IOException("xml read"));

        commandHandler.handle(state, "savetxt");
        commandHandler.handle(state, "loadtxt");
        commandHandler.handle(state, "savexml");
        commandHandler.handle(state, "loadxml");

        String output = console();
        assertTrue(output.contains("Failed to save board: disk full"));
        assertTrue(output.contains("Failed to load board: missing"));
        assertTrue(output.contains("Failed to save XML: xml write"));
        assertTrue(output.contains("Failed to load XML: xml read"));
    }

    @Test
    void shouldHandleHelpScoresAndExitCommands() {
        when(highScoreRepository.findAllOrderedByWinsDesc())
                .thenReturn(List.of(new HighScore("Szabi", 2)));

        assertFalse(commandHandler.handle(state, "help").shouldExit());
        assertFalse(commandHandler.handle(state, "scores").shouldExit());
        assertTrue(commandHandler.handle(state, "exit").shouldExit());
        assertTrue(commandHandler.handle(state, "quit").shouldExit());

        String output = console();
        assertTrue(output.contains("Commands:"));
        assertTrue(output.contains("1. Szabi - 2 win(s)"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void shouldHandleBlankAndUnknownCommands() {
        CommandResult blank = commandHandler.handle(state, "   ");
        CommandResult unknown = commandHandler.handle(state, "foobar");

        assertEquals(state, blank.nextState());
        assertEquals(state, unknown.nextState());
        assertTrue(console().contains("Invalid command."));
    }

    private String console() {
        return outputBuffer.toString(StandardCharsets.UTF_8);
    }
}