package hu.nye.progtech.rushhour.service;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AiMoveGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(AiMoveGenerator.class);

    private final MoveValidator moveValidator;
    private final Random random;

    public AiMoveGenerator(MoveValidator moveValidator, Random random) {
        this.moveValidator = Objects.requireNonNull(moveValidator, "MoveValidator must not be null");
        this.random = Objects.requireNonNull(random, "Random must not be null");
    }
    public Optional<Move> selectMove(Board board) {
        Objects.requireNonNull(board, "Board must not be null");
        List<Vehicle> vehicles = board.vehicles();
        if (vehicles.isEmpty() || !moveValidator.hasAnyValidMove(board)) {
            return Optional.empty();
        }

        while (true) {
            Vehicle candidate = vehicles.get(random.nextInt(vehicles.size()));
            List<Move> validMoves = moveValidator.getValidMoves(board, candidate.id());
            if (!validMoves.isEmpty()) {
                Move chosen = validMoves.get(random.nextInt(validMoves.size()));
                LOGGER.debug("AI selected move {}", chosen);
                return Optional.of(chosen);
            }
        }
    }
}
