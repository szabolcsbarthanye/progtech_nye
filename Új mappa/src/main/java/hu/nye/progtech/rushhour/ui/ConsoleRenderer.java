package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.persistence.HighScore;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class ConsoleRenderer {
    public String renderBoard(Board board) {
        Objects.requireNonNull(board, "Board must not be null");
        char[][] grid = new char[board.rows()][board.cols()];
        for (char[] row : grid) {
            Arrays.fill(row, '.');
        }
        for (Vehicle vehicle : board.vehicles()) {
            for (Position pos : vehicle.occupiedPositions()) {
                grid[pos.row()][pos.col()] = vehicle.id();
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("     ");
        for (int col = 0; col < board.cols(); col++) {
            sb.append((char) ('a' + col)).append(' ');
        }
        sb.append(System.lineSeparator());

        for (int row = 0; row < board.rows(); row++) {
            sb.append(String.format("%2d | ", row + 1));
            for (int col = 0; col < board.cols(); col++) {
                sb.append(grid[row][col]).append(' ');
            }
            sb.append('|');
            if (board.humanExit().row() == row && board.humanExit().col() == board.cols() - 1) {
                sb.append(" -> EXIT A");
            }
            if (board.aiExit().row() == row && board.aiExit().col() == 0) {
                sb.append(" (EXIT B on left)");
            }
            sb.append(System.lineSeparator());
        }

        sb.append(String.format(
                "Exits -> A: %s | B: %s",
                formatCoordinate(board.humanExit()),
                formatCoordinate(board.aiExit())));
        return sb.toString();
    }
    public String renderHighScores(List<HighScore> scores) {
        Objects.requireNonNull(scores, "Scores must not be null");
        if (scores.isEmpty()) {
            return "=== HIGH SCORES ===" + System.lineSeparator() + "No wins recorded yet.";
        }
        StringBuilder sb = new StringBuilder("=== HIGH SCORES ===").append(System.lineSeparator());
        for (int i = 0; i < scores.size(); i++) {
            HighScore score = scores.get(i);
            sb.append(String.format("%d. %s - %d win(s)", i + 1, score.playerName(), score.wins()));
            if (i < scores.size() - 1) {
                sb.append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    private String formatCoordinate(Position position) {
        return String.valueOf((char) ('a' + position.col())) + (position.row() + 1);
    }
}

