package hu.nye.progtech.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class InputParserTest {

    private final InputParser parser = new InputParser();

    @Test
    void shouldParseFullAndShortDirectionCommands() {
        assertEquals(Optional.of(new Move('A', Direction.RIGHT, 2)), parser.parseMove("a right 2"));
        assertEquals(Optional.of(new Move('B', Direction.LEFT, 3)), parser.parseMove("B l 3"));
        assertEquals(Optional.of(new Move('1', Direction.UP, 1)), parser.parseMove("1 u 1"));
        assertEquals(Optional.of(new Move('2', Direction.DOWN, 4)), parser.parseMove("2 down 4"));
    }

    @Test
    void shouldReturnEmptyForInvalidInputs() {
        assertTrue(parser.parseMove(null).isEmpty());
        assertTrue(parser.parseMove("   ").isEmpty());
        assertTrue(parser.parseMove("A right").isEmpty());
        assertTrue(parser.parseMove("AA right 1").isEmpty());
        assertTrue(parser.parseMove("A diagonal 1").isEmpty());
        assertTrue(parser.parseMove("A right 0").isEmpty());
        assertTrue(parser.parseMove("A right abc").isEmpty());
    }
}