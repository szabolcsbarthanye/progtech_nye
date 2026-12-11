package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.persistence.XmlGameRepository;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Objects;

public class SaveXmlCommand implements Command {

    private static final String DEFAULT_FILE = "savegame.xml";

    private final XmlGameRepository xmlGameRepository;
    private final PrintStream out;


    public SaveXmlCommand(XmlGameRepository xmlGameRepository, PrintStream out) {
        this.xmlGameRepository = Objects.requireNonNull(xmlGameRepository);
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public boolean canProcess(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }
        String[] tokens = input.trim().split("\\s+");
        return "savexml".equalsIgnoreCase(tokens[0]);
    }

    @Override
    public CommandResult process(GameState state, String input) {
        String[] tokens = input.trim().split("\\s+");
        Path path = Path.of(tokens.length > 1 ? tokens[1] : DEFAULT_FILE);
        try {
            xmlGameRepository.saveGameState(state, path);
            out.println("Game state saved to XML: " + path);
        } catch (IOException e) {
            out.println("Failed to save XML: " + e.getMessage());
        }
        return new CommandResult(state, false);
    }
}