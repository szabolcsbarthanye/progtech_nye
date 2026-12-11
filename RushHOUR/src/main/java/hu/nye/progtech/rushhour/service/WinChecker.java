package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import java.util.Objects;
import java.util.Optional;

public class WinChecker {

    public static final char HUMAN_CAR_ID = 'A';
    public static final char AI_CAR_ID = 'B';

    public Optional<PlayerType> findWinner(Board board) {
        Objects.requireNonNull(board, "Board must not be null");
        if (isVehicleAtExit(board, HUMAN_CAR_ID, board.humanExit())) {
            return Optional.of(PlayerType.HUMAN);
        }
        if (isVehicleAtExit(board, AI_CAR_ID, board.aiExit())) {
            return Optional.of(PlayerType.AI);
        }
        return Optional.empty();
    }

    private boolean isVehicleAtExit(Board board, char vehicleId, Position exit) {
        return board.vehicles().stream()
                .filter(vehicle -> vehicle.id() == vehicleId)
                .findFirst()
                .map(vehicle -> vehicle.occupiedPositions().contains(exit))
                .orElse(false);
    }
}