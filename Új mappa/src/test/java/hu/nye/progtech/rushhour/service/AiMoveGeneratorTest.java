package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AiMoveGeneratorTest {
    @Mock
    private MoveValidator moveValidator;

    @Mock
    private Random random;

    private AiMoveGenerator aiMoveGenerator;
    private Board board;

    @BeforeEach
    void setUp() {
        aiMoveGenerator = new AiMoveGenerator(moveValidator, random);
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
    void shouldRetryUntilMovableVehicleFoundAndPickMove() {
        Move expectedMove = new Move('B', Direction.LEFT, 2);
        when(moveValidator.hasAnyValidMove(board)).thenReturn(true);
        when(random.nextInt(2)).thenReturn(0, 1);
        when(moveValidator.getValidMoves(board, 'A')).thenReturn(List.of());
        when(moveValidator.getValidMoves(board, 'B')).thenReturn(List.of(expectedMove));
        when(random.nextInt(1)).thenReturn(0);

        Optional<Move> selected = aiMoveGenerator.selectMove(board);

        assertEquals(Optional.of(expectedMove), selected);
    }

    @Test
    void shouldReturnEmptyWhenNoValidMovesExist() {
        when(moveValidator.hasAnyValidMove(board)).thenReturn(false);

        assertTrue(aiMoveGenerator.selectMove(board).isEmpty());
    }
}
