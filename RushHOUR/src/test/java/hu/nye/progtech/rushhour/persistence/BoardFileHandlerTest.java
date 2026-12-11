package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BoardFileHandlerTest {
    private final BoardFileHandler handler = new BoardFileHandler();

    @Test
    void shouldSaveAndReloadBoardWithoutDataLoss(@TempDir Path tempDir) throws IOException {
        Board original = new Board(
                6,
                12,
                new Position(2, 11),
                new Position(3, 0),
                List.of(
                        new Vehicle('A', new Position(2, 1), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(3, 9), 2, Orientation.HORIZONTAL),
                        new Vehicle('1', new Position(1, 4), 3, Orientation.VERTICAL)));
        Path file = tempDir.resolve("board.txt");

        handler.saveBoard(original, file);
        Board loaded = handler.loadBoard(file);

        assertEquals(original, loaded);
    }

    @Test
    void shouldThrowIoExceptionForMalformedFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("broken.txt");
        Files.writeString(file, "6 12\ninvalid line\n");

        assertThrows(IOException.class, () -> handler.loadBoard(file));
    }
}
