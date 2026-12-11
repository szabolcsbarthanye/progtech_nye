package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MoveValidatorTest {
    private MoveValidator validator;
    private Board board;

    @BeforeEach
    void setUp() {
        validator = new MoveValidator();
        board = new Board(
                6,
                6,
                new Position(2, 5),
                new Position(3, 0),
                List.of(
                        new Vehicle('A', new Position(2, 0), 2, Orientation.HORIZONTAL),
                        new Vehicle('1', new Position(1, 3), 3, Orientation.VERTICAL)));
    }

    @Test
    void shouldAllowValidLongMoveAlongVehicleAxis() {
        assertTrue(validator.isValidMove(board, new Move('A', Direction.RIGHT, 1)));
        assertTrue(validator.isValidMove(board, new Move('1', Direction.DOWN, 2)));
    }

    @Test
    void shouldRejectMovePerpendicularToOrientation() {
        assertFalse(validator.isValidMove(board, new Move('A', Direction.UP, 1)));
        assertFalse(validator.isValidMove(board, new Move('1', Direction.LEFT, 1)));
    }

    @Test
    void shouldRejectCollisionAndJumpingOverVehicle() {
        assertFalse(validator.isValidMove(board, new Move('A', Direction.RIGHT, 2)));
        assertFalse(validator.isValidMove(board, new Move('A', Direction.RIGHT, 3)));
    }

    @Test
    void shouldRejectMoveOutOfBoardBounds() {
        assertFalse(validator.isValidMove(board, new Move('A', Direction.LEFT, 1)));
        assertFalse(validator.isValidMove(board, new Move('1', Direction.DOWN, 3)));
    }

    @Test
    void shouldRejectNullInputsAndUnknownVehicle() {
        assertFalse(validator.isValidMove(null, new Move('A', Direction.RIGHT, 1)));
        assertFalse(validator.isValidMove(board, null));
        assertFalse(validator.isValidMove(board, new Move('Z', Direction.RIGHT, 1)));
    }

    @Test
    void shouldListAllValidMovesForVehicle() {
        List<Move> movesForA = validator.getValidMoves(board, 'A');
        assertEquals(List.of(new Move('A', Direction.RIGHT, 1)), movesForA);
        assertTrue(validator.getValidMoves(board, 'Z').isEmpty());
        assertTrue(validator.getValidMoves(null, 'A').isEmpty());
    }

    @Test
    void shouldDetectWhetherAnyValidMoveExists() {
        assertTrue(validator.hasAnyValidMove(board));
        assertFalse(validator.hasAnyValidMove(null));

        Board deadlocked = new Board(
                2,
                2,
                new Position(0, 1),
                new Position(1, 0),
                List.of(
                        new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(1, 0), 2, Orientation.HORIZONTAL)));
        assertFalse(validator.hasAnyValidMove(deadlocked));
    }
}
