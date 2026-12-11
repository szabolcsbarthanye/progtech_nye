package hu.nye.progtech.rushhour.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DefaultBoardFactoryTest {

    @Test
    void shouldCreateValidNonOverlappingRandom6x12Boards() {
        DefaultBoardFactory factory = new DefaultBoardFactory(new Random(42L));

        for (int i = 0; i < 20; i++) {
            Board board = factory.createDefaultBoard();

            assertEquals(6, board.rows());
            assertEquals(12, board.cols());
            assertEquals(11, board.humanExit().col());
            assertEquals(0, board.aiExit().col());
            assertNotEquals(board.humanExit().row(), board.aiExit().row());
            assertTrue(board.vehicles().size() >= 3);

            List<Position> allPositions = board.vehicles().stream()
                    .flatMap(v -> v.occupiedPositions().stream())
                    .toList();
            Set<Position> uniquePositions = new HashSet<>(allPositions);

            assertEquals(allPositions.size(), uniquePositions.size());
            assertTrue(allPositions.stream().allMatch(
                    p -> p.row() >= 0 && p.row() < 6 && p.col() >= 0 && p.col() < 12));

            for (Vehicle vehicle : board.vehicles()) {
                if (vehicle.id() == 'A') {
                    assertFalse(vehicle.occupiedPositions().contains(board.humanExit()));
                } else if (vehicle.id() == 'B') {
                    assertFalse(vehicle.occupiedPositions().contains(board.aiExit()));
                } else if (vehicle.orientation() == Orientation.HORIZONTAL) {
                    assertNotEquals(board.humanExit().row(), vehicle.startPosition().row());
                    assertNotEquals(board.aiExit().row(), vehicle.startPosition().row());
                }
            }
        }
    }

    @Test
    void shouldGenerateDifferentBoardsForDifferentSeeds() {
        Board first = new DefaultBoardFactory(new Random(1L)).createDefaultBoard();
        Board second = new DefaultBoardFactory(new Random(2L)).createDefaultBoard();

        assertNotEquals(first, second);
    }
}