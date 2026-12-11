package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.persistence.XmlGameRepository;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Objects;

public class LoadXmlCommand implements Command {

    private static final String DEFAULT_FILE = "savegame.xml";

    private final XmlGameRepository xmlGameRepository;
    private final PrintStream out;
    public LoadXmlCommand(XmlGameRepository xmlGameRepository, PrintStream out) {
        this.xmlGameRepository = Objects.requireNonNull(xmlGameRepository);
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public boolean canProcess(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }
        String[] tokens = input.trim().split("\\s+");
        return "loadxml".equalsIgnoreCase(tokens[0]);
    }

    @Override
    public CommandResult process(GameState state, String input) {
        String[] tokens = input.trim().split("\\s+");
        Path path = Path.of(tokens.length > 1 ? tokens[1] : DEFAULT_FILE);
        try {
            GameState loaded = xmlGameRepository.loadGameState(path);
            out.println("Game state loaded from XML: " + path);
            return new CommandResult(loaded, false);
        } catch (IOException e) {
            out.println("Failed to load XML: " + e.getMessage());
            return new CommandResult(state, false);
        }
    }
}
