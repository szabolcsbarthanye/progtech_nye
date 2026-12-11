package hu.nye.progtech.rushhour.model;

import java.util.Objects;


public record Move(char vehicleId, Direction direction, int steps) {

    public Move {
        Objects.requireNonNull(direction, "Direction must not be null");
        if (steps <= 0) {
            throw new IllegalArgumentException("Steps must be positive");
        }
    }
}