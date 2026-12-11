package hu.nye.progtech.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.persistence.HighScore;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConsoleRendererTest {

    private final ConsoleRenderer renderer = new ConsoleRenderer();

    @Test
    void shouldRenderBoardWithHeadersVehiclesAndExits() {
        Board board = new Board(
                4,
                4,
                new Position(1, 3),
                new Position(2, 0),
                List.of(new Vehicle('A', new Position(1, 0), 2, Orientation.HORIZONTAL)));

        String rendered = renderer.renderBoard(board);

        assertTrue(rendered.contains("a b c d"));
        assertTrue(rendered.contains("A A . ."));
        assertTrue(rendered.contains("EXIT A"));
        assertTrue(rendered.contains("EXIT B"));
    }

    @Test
    void shouldRenderEmptyAndPopulatedHighScores() {
        assertTrue(renderer.renderHighScores(List.of()).contains("No wins recorded yet."));

        String table = renderer.renderHighScores(List.of(new HighScore("Szabi", 3)));
        assertTrue(table.contains("1. Szabi - 3 win(s)"));
    }
}