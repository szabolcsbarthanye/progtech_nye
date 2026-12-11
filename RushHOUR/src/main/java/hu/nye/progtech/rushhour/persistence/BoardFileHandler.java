package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoardFileHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileHandler.class);
    public void saveBoard(Board board, Path path) throws IOException {
        Objects.requireNonNull(board, "Board must not be null");
        Objects.requireNonNull(path, "Path must not be null");

        List<String> lines = new ArrayList<>();
        lines.add(board.rows() + " " + board.cols());
        lines.add(board.humanExit().row() + " " + board.humanExit().col());
        lines.add(board.aiExit().row() + " " + board.aiExit().col());
        for (Vehicle vehicle : board.vehicles()) {
            lines.add(String.format(
                    "%c %d %d %d %s",
                    vehicle.id(),
                    vehicle.startPosition().row(),
                    vehicle.startPosition().col(),
                    vehicle.length(),
                    vehicle.orientation().name()));
        }

        Files.write(path, lines, StandardCharsets.UTF_8);
        LOGGER.info("Saved board to text file {}", path);
    }

    /**
     * Loads a board layout from a text file.
     *
     * @param path source file path
     * @return parsed board instance
     * @throws IOException if reading fails or the file format is invalid
     */
    public Board loadBoard(Path path) throws IOException {
        Objects.requireNonNull(path, "Path must not be null");
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .toList();

        if (lines.size() < 4) {
            throw new IOException("Board file is incomplete: " + path);
        }

        try {
            int[] dims = parseTwoInts(lines.get(0));
            int[] humanExit = parseTwoInts(lines.get(1));
            int[] aiExit = parseTwoInts(lines.get(2));

            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 3; i < lines.size(); i++) {
                vehicles.add(parseVehicle(lines.get(i)));
            }

            Board board = new Board(
                    dims[0],
                    dims[1],
                    new Position(humanExit[0], humanExit[1]),
                    new Position(aiExit[0], aiExit[1]),
                    vehicles);
            LOGGER.info("Loaded board from text file {}", path);
            return board;
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid board file format: " + path, e);
        }
    }

    private int[] parseTwoInts(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Expected 2 integers, got: " + line);
        }
        return new int[] {Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
    }

    private Vehicle parseVehicle(String line) {
        String[] parts = line.split("\\s+");
        if (parts.length != 5 || parts[0].length() != 1) {
            throw new IllegalArgumentException("Invalid vehicle definition: " + line);
        }
        char id = parts[0].charAt(0);
        int row = Integer.parseInt(parts[1]);
        int col = Integer.parseInt(parts[2]);
        int length = Integer.parseInt(parts[3]);
        Orientation orientation = Orientation.valueOf(parts[4].toUpperCase());
        return new Vehicle(id, new Position(row, col), length, orientation);
    }
}
