package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public record Vehicle(char id, Position startPosition, int length, Orientation orientation) {

    public Vehicle {
        Objects.requireNonNull(startPosition, "Start position must not be null");
        Objects.requireNonNull(orientation, "Orientation must not be null");
        if (length < 2) {
            throw new IllegalArgumentException("Vehicle length must be at least 2");
        }
    }

    public List<Position> occupiedPositions() {
        List<Position> positions = new ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            int row = startPosition.row() + (orientation == Orientation.VERTICAL ? i : 0);
            int col = startPosition.col() + (orientation == Orientation.HORIZONTAL ? i : 0);
            positions.add(new Position(row, col));
        }
        return List.copyOf(positions);
    }

    public Vehicle moved(Direction direction, int steps) {
        return new Vehicle(id, startPosition.translate(direction, steps), length, orientation);
    }
}