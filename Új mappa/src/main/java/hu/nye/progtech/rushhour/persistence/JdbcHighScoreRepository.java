package hu.nye.progtech.rushhour.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JdbcHighScoreRepository {

        public static final String DEFAULT_JDBC_URL = "jdbc:h2:./rushhour-db";
        public static final String DEFAULT_USER = "sa";
        public static final String DEFAULT_PASSWORD = "";

        private static final Logger LOGGER = LoggerFactory.getLogger(JdbcHighScoreRepository.class);

        private static final String CREATE_TABLE_SQL =
                "CREATE TABLE IF NOT EXISTS high_scores ("
                        + "player_name VARCHAR(100) PRIMARY KEY, "
                        + "wins INT NOT NULL)";

        private static final String SELECT_WINS_SQL =
                "SELECT wins FROM high_scores WHERE player_name = ?";

        private static final String INSERT_PLAYER_SQL =
                "INSERT INTO high_scores (player_name, wins) VALUES (?, 1)";

        private static final String UPDATE_WINS_SQL =
                "UPDATE high_scores SET wins = ? WHERE player_name = ?";

        private static final String SELECT_ALL_SQL =
                "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";

        private final String jdbcUrl;
        private final String user;
        private final String password;

        /**
         * Creates a repository using the default local H2 database file.
         */
        public JdbcHighScoreRepository() {
            this(DEFAULT_JDBC_URL, DEFAULT_USER, DEFAULT_PASSWORD);
        }
        public JdbcHighScoreRepository(String jdbcUrl, String user, String password) {
            this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "JDBC URL must not be null");
            this.user = Objects.requireNonNull(user, "User must not be null");
            this.password = Objects.requireNonNull(password, "Password must not be null");
            initSchema();
        }
        public void recordWin(String playerName) {
            Objects.requireNonNull(playerName, "Player name must not be null");
            String trimmed = playerName.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Player name must not be blank");
            }

            try (Connection connection = openConnection()) {
                OptionalInt existingWins = findWins(connection, trimmed);
                if (existingWins.isEmpty()) {
                    insertPlayer(connection, trimmed);
                } else {
                    updateWins(connection, trimmed, existingWins.getAsInt() + 1);
                }
                LOGGER.info("Recorded win for player {}", trimmed);
            } catch (SQLException e) {
                LOGGER.error("Failed to record win for player {}", trimmed, e);
                throw new IllegalStateException("Database error while recording win", e);
            }
        }
        public List<HighScore> findAllOrderedByWinsDesc() {
            List<HighScore> scores = new ArrayList<>();
            try (Connection connection = openConnection()) {
                try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL)) {
                    try (ResultSet rs = statement.executeQuery()) {
                        while (rs.next()) {
                            scores.add(new HighScore(rs.getString("player_name"), rs.getInt("wins")));
                        }
                    }
                }
            } catch (SQLException e) {
                LOGGER.error("Failed to fetch high scores", e);
                throw new IllegalStateException("Database error while loading high scores", e);
            }
            return List.copyOf(scores);
        }

        private void initSchema() {
            try (Connection connection = openConnection()) {
                try (Statement statement = connection.createStatement()) {
                    statement.execute(CREATE_TABLE_SQL);
                }
                LOGGER.debug("Initialized high_scores table in H2 database");
            } catch (SQLException e) {
                LOGGER.error("Failed to initialize database schema", e);
                throw new IllegalStateException("Database initialization failed", e);
            }
        }

        private OptionalInt findWins(Connection connection, String playerName) throws SQLException {
            try (PreparedStatement statement = connection.prepareStatement(SELECT_WINS_SQL)) {
                statement.setString(1, playerName);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        return OptionalInt.of(rs.getInt("wins"));
                    }
                    return OptionalInt.empty();
                }
            }
        }

        private void insertPlayer(Connection connection, String playerName) throws SQLException {
            try (PreparedStatement statement = connection.prepareStatement(INSERT_PLAYER_SQL)) {
                statement.setString(1, playerName);
                statement.executeUpdate();
            }
        }

        private void updateWins(Connection connection, String playerName, int wins) throws SQLException {
            try (PreparedStatement statement = connection.prepareStatement(UPDATE_WINS_SQL)) {
                statement.setInt(1, wins);
                statement.setString(2, playerName);
                statement.executeUpdate();
            }
        }

        private Connection openConnection() throws SQLException {
            return DriverManager.getConnection(jdbcUrl, user, password);
        }
}
