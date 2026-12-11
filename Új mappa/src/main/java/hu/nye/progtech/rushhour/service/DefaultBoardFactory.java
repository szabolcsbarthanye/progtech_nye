package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

public class DefaultBoardFactory {

    private static final int ROWS = 6;
    private static final int COLS = 12;
    private static final int OBSTACLE_COUNT = 6;
    private static final int MAX_PLACEMENT_ATTEMPTS = 100;

    private final Random random;


    public DefaultBoardFactory() {
        this(new Random());
    }


    public DefaultBoardFactory(Random random) {
        this.random = Objects.requireNonNull(random, "Random must not be null");
    }

    public Board createDefaultBoard() {
        int rowA = random.nextInt(ROWS);
        int rowB = (rowA + 1 + random.nextInt(ROWS - 1)) % ROWS;
        int colA = random.nextInt(4);
        int colB = COLS - 2 - random.nextInt(4);

        Position humanExit = new Position(rowA, COLS - 1);
        Position aiExit = new Position(rowB, 0);

        Vehicle carA = new Vehicle('A', new Position(rowA, colA), 2, Orientation.HORIZONTAL);
        Vehicle carB = new Vehicle('B', new Position(rowB, colB), 2, Orientation.HORIZONTAL);

        List<Vehicle> vehicles = new ArrayList<>();
        Set<Position> occupied = new HashSet<>();
        addVehicle(vehicles, occupied, carA);
        addVehicle(vehicles, occupied, carB);

        for (int i = 1; i <= OBSTACLE_COUNT; i++) {
            char id = (char) ('0' + i);
            placeRandomObstacle(id, rowA, rowB, occupied)
                    .ifPresent(obstacle -> addVehicle(vehicles, occupied, obstacle));
        }

        return new Board(ROWS, COLS, humanExit, aiExit, vehicles);
    }

    private Optional<Vehicle> placeRandomObstacle(
            char id, int rowA, int rowB, Set<Position> occupied) {
        for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS; attempt++) {
            Orientation orientation =
                    random.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
            int length = random.nextBoolean() ? 2 : 3;

            int maxRow = orientation == Orientation.VERTICAL ? ROWS - length : ROWS - 1;
            int maxCol = orientation == Orientation.HORIZONTAL ? COLS - length : COLS - 1;
            int row = random.nextInt(maxRow + 1);
            int col = random.nextInt(maxCol + 1);

            if (orientation == Orientation.HORIZONTAL && (row == rowA || row == rowB)) {
                continue;
            }

            Vehicle candidate = new Vehicle(id, new Position(row, col), length, orientation);
            boolean overlaps = candidate.occupiedPositions().stream().anyMatch(occupied::contains);
            if (!overlaps) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private void addVehicle(List<Vehicle> vehicles, Set<Position> occupied, Vehicle vehicle) {
        vehicles.add(vehicle);
        occupied.addAll(vehicle.occupiedPositions());
    }
}