package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class MoveValidator {

    public boolean isValidMove(Board board, Move move) {
        if (board == null || move == null) {
            return false;
        }
        Optional<Vehicle> optionalVehicle = findVehicle(board, move.vehicleId());
        if (optionalVehicle.isEmpty()) {
            return false;
        }
        Vehicle vehicle = optionalVehicle.get();
        if (vehicle.orientation() != move.direction().getOrientation()) {
            return false;
        }
        Set<Position> occupiedByOthers = board.vehicles().stream()
                .filter(other -> other.id() != vehicle.id())
                .flatMap(other -> other.occupiedPositions().stream())
                .collect(Collectors.toSet());

        for (int step = 1; step <= move.steps(); step++) {
            Vehicle shifted = vehicle.moved(move.direction(), step);
            for (Position pos : shifted.occupiedPositions()) {
                if (!isInsideBoard(board, pos) || occupiedByOthers.contains(pos)) {
                    return false;
                }
            }
        }
        return true;
    }

    public List<Move> getValidMoves(Board board, char vehicleId) {
        if (board == null) {
            return List.of();
        }
        Optional<Vehicle> optionalVehicle = findVehicle(board, vehicleId);
        if (optionalVehicle.isEmpty()) {
            return List.of();
        }
        Vehicle vehicle = optionalVehicle.get();
        List<Direction> directions = vehicle.orientation() == Orientation.HORIZONTAL
                ? List.of(Direction.LEFT, Direction.RIGHT)
                : List.of(Direction.UP, Direction.DOWN);

        List<Move> validMoves = new ArrayList<>();
        for (Direction direction : directions) {
            int step = 1;
            while (true) {
                Move candidate = new Move(vehicleId, direction, step);
                if (!isValidMove(board, candidate)) {
                    break;
                }
                validMoves.add(candidate);
                step++;
            }
        }
        return List.copyOf(validMoves);
    }

    public boolean hasAnyValidMove(Board board) {
        if (board == null) {
            return false;
        }
        return board.vehicles().stream()
                .anyMatch(vehicle -> !getValidMoves(board, vehicle.id()).isEmpty());
    }

    private Optional<Vehicle> findVehicle(Board board, char vehicleId) {
        return board.vehicles().stream()
                .filter(vehicle -> vehicle.id() == vehicleId)
                .findFirst();
    }

    private boolean isInsideBoard(Board board, Position pos) {
        return pos.row() >= 0
                && pos.row() < board.rows()
                && pos.col() >= 0
                && pos.col() < board.cols();
    }
}