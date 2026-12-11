package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
 class BoardUpdaterTest {
    @Mock
    private MoveValidator moveValidator;

    private BoardUpdater boardUpdater;
    private Board board;

    @BeforeEach
    void setUp() {
        boardUpdater = new BoardUpdater(moveValidator);
        board = new Board(
                6,
                6,
                new Position(2, 5),
                new Position(3, 0),
                List.of(
                        new Vehicle('A', new Position(2, 0), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(3, 4), 2, Orientation.HORIZONTAL)));
    }

    @Test
    void shouldReturnNewBoardWithMovedVehicleWhenMoveIsValid() {
        Move move = new Move('A', Direction.RIGHT, 2);
        when(moveValidator.isValidMove(board, move)).thenReturn(true);

        Board updated = boardUpdater.applyMove(board, move);

        assertEquals(new Position(2, 2), updated.vehicles().get(0).startPosition());
        assertEquals(new Position(3, 4), updated.vehicles().get(1).startPosition());
        assertEquals(new Position(2, 0), board.vehicles().get(0).startPosition());
        verify(moveValidator).isValidMove(board, move);
    }

    @Test
    void shouldThrowExceptionWhenMoveIsInvalid() {
        Move move = new Move('A', Direction.UP, 1);
        when(moveValidator.isValidMove(board, move)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> boardUpdater.applyMove(board, move));
    }
}
