package hu.nye.progtech.rushhour.model;

import java.util.List;
import java.util.Objects;


public record Board(
        int rows,
        int cols,
        Position humanExit,
        Position aiExit,
        List<Vehicle> vehicles) {

    public Board {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive");
        }
        Objects.requireNonNull(humanExit, "Human exit must not be null");
        Objects.requireNonNull(aiExit, "AI exit must not be null");
        Objects.requireNonNull(vehicles, "Vehicles list must not be null");
        vehicles = List.copyOf(vehicles);
    }
}