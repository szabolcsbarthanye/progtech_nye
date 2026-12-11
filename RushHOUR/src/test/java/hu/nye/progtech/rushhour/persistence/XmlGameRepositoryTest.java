package hu.nye.progtech.rushhour.persistence;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class XmlGameRepositoryTest {

    private final XmlGameRepository repository = new XmlGameRepository();

    @Test
    void shouldSaveAndReloadGameStateViaXml(@TempDir Path tempDir) throws IOException {
        Board board = new Board(
                6,
                12,
                new Position(2, 11),
                new Position(3, 0),
                List.of(
                        new Vehicle('A', new Position(2, 3), 2, Orientation.HORIZONTAL),
                        new Vehicle('B', new Position(3, 8), 2, Orientation.HORIZONTAL)));
        GameState original = new GameState(board, "Szabi", PlayerType.HUMAN);
        Path xmlFile = tempDir.resolve("savegame.xml");

        repository.saveGameState(original, xmlFile);
        GameState loaded = repository.loadGameState(xmlFile);

        assertEquals(original, loaded);
    }

    @Test
    void shouldThrowIoExceptionForCorruptedXml(@TempDir Path tempDir) throws IOException {
        Path xmlFile = tempDir.resolve("corrupted.xml");
        Files.writeString(xmlFile, "<gameState><broken></gameState>");

        assertThrows(IOException.class, () -> repository.loadGameState(xmlFile));
    }
}