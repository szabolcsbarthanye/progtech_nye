package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoardUpdater {

        private static final Logger LOGGER = LoggerFactory.getLogger(BoardUpdater.class);

        private final MoveValidator moveValidator;

        public BoardUpdater(MoveValidator moveValidator) {
            this.moveValidator = Objects.requireNonNull(moveValidator, "MoveValidator must not be null");
        }

        public Board applyMove(Board board, Move move) {
            Objects.requireNonNull(board, "Board must not be null");
            Objects.requireNonNull(move, "Move must not be null");
            if (!moveValidator.isValidMove(board, move)) {
                throw new IllegalArgumentException("Invalid move: " + move);
            }

            List<Vehicle> updatedVehicles = board.vehicles().stream()
                    .map(v -> v.id() == move.vehicleId() ? v.moved(move.direction(), move.steps()) : v)
                    .toList();

            LOGGER.debug("Applied move {}", move);
            return new Board(
                    board.rows(),
                    board.cols(),
                    board.humanExit(),
                    board.aiExit(),
                    updatedVehicles);
        }
    }