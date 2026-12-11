package hu.nye.progtech.rushhour.commands;

import hu.nye.progtech.rushhour.model.GameState;
import java.io.PrintStream;
import java.util.Objects;

    public class HelpCommand implements Command {

        public static final String HELP_TEXT = String.join(
                System.lineSeparator(),
                "Commands:",
                "  <vehicle> <up|down|left|right> <steps>  - Slide a vehicle (e.g. A right 2)",
                "  savetxt [file]                          - Save current board to text file",
                "  loadtxt [file]                          - Load board from text file",
                "  savexml [file]                          - Save full game state to XML",
                "  loadxml [file]                          - Load saved game state from XML",
                "  scores                                  - Display high score table",
                "  help                                    - Show this help message",
                "  exit                                    - Quit the game");

        private final PrintStream out;
        public HelpCommand(PrintStream out) {
            this.out = Objects.requireNonNull(out, "Output stream must not be null");
        }

        @Override
        public boolean canProcess(String input) {
            return input != null && "help".equalsIgnoreCase(input.trim());
        }

        @Override
        public CommandResult process(GameState state, String input) {
            out.println(HELP_TEXT);
            return new CommandResult(state, false);
        }
    }
