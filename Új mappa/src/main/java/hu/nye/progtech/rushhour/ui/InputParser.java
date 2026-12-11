package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import java.util.Locale;
import java.util.Optional;

public class InputParser {
    public Optional<Move> parseMove(String input) {
        if (input == null || input.isBlank()) {
            return Optional.empty();
        }
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 3 || parts[0].length() != 1) {
            return Optional.empty();
        }

        char vehicleId = Character.toUpperCase(parts[0].charAt(0));
        Optional<Direction> direction = parseDirection(parts[1]);
        if (direction.isEmpty()) {
            return Optional.empty();
        }

        try {
            int steps = Integer.parseInt(parts[2]);
            if (steps <= 0) {
                return Optional.empty();
            }
            return Optional.of(new Move(vehicleId, direction.get(), steps));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private Optional<Direction> parseDirection(String token) {
        String normalized = token.toLowerCase(Locale.ROOT);
        if ("up".equals(normalized) || "u".equals(normalized)) {
            return Optional.of(Direction.UP);
        }
        if ("down".equals(normalized) || "d".equals(normalized)) {
            return Optional.of(Direction.DOWN);
        }
        if ("left".equals(normalized) || "l".equals(normalized)) {
            return Optional.of(Direction.LEFT);
        }
        if ("right".equals(normalized) || "r".equals(normalized)) {
            return Optional.of(Direction.RIGHT);
        }
        return Optional.empty();
    }
}

