package hu.nye.progtech.rushhour.persistence;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcHighScoreRepositoryTest {

    private JdbcHighScoreRepository repository;

    @BeforeEach
    void setUp() {
        String url = "jdbc:h2:mem:rushhour_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
        repository = new JdbcHighScoreRepository(url, "sa", "");
    }

    @Test
    void shouldReturnEmptyListInitially() {
        assertTrue(repository.findAllOrderedByWinsDesc().isEmpty());
    }

    @Test
    void shouldInsertIncrementAndSortHighScores() {
        repository.recordWin("Anna");
        repository.recordWin("Szabi");
        repository.recordWin("Szabi");

        List<HighScore> scores = repository.findAllOrderedByWinsDesc();

        assertEquals(
                List.of(new HighScore("Szabi", 2), new HighScore("Anna", 1)),
                scores);
    }

    @Test
    void shouldRejectBlankPlayerName() {
        assertThrows(IllegalArgumentException.class, () -> repository.recordWin("   "));
    }
}