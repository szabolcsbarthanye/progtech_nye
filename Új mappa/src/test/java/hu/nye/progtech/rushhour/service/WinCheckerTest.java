package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WinCheckerTest {
    private final WinChecker winChecker = new WinChecker();

    @Test
    void shouldReturnHumanWhenCarAReachesHumanExit() {
        Board board = new Board(
                6,
                6,
                new Position(2, 5),
                new Position(3, 0),
                List.of(new Vehicle('A', new Position(2, 4), 2, Orientation.HORIZONTAL)));

        assertEquals(Optional.of(PlayerType.HUMAN), winChecker.findWinner(board));
    }

    @Test
    void shouldReturnAiWhenCarBReachesAiExit() {
        Board board = new Board(
                6,
                6,
                new Position(2, 5),
                new Position(3, 0),
                List.of(new Vehicle('B', new Position(3, 0), 2, Orientation.HORIZONTAL)));

        assertEquals(Optional.of(PlayerType.AI), winChecker.findWinner(board));
    }

    @Test
    void shouldReturnEmptyWhenNeitherCarIsAtExit() {
        Board board = new Board(
                6,
                6,
                new Position(2, 5),
                new Position(3, 0),
                List.of(
                        new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(3, 3), 2, Orientation.HORIZONTAL)));

        assertTrue(winChecker.findWinner(board).isEmpty());
    }
}
