package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.commands.CommandHandler;
import hu.nye.progtech.rushhour.commands.ExitCommand;
import hu.nye.progtech.rushhour.commands.HelpCommand;
import hu.nye.progtech.rushhour.commands.LoadTxtCommand;
import hu.nye.progtech.rushhour.commands.LoadXmlCommand;
import hu.nye.progtech.rushhour.commands.MoveCommand;
import hu.nye.progtech.rushhour.commands.SaveTxtCommand;
import hu.nye.progtech.rushhour.commands.SaveXmlCommand;
import hu.nye.progtech.rushhour.commands.ScoresCommand;
import hu.nye.progtech.rushhour.persistence.BoardFileHandler;
import hu.nye.progtech.rushhour.persistence.JdbcHighScoreRepository;
import hu.nye.progtech.rushhour.persistence.XmlGameRepository;
import hu.nye.progtech.rushhour.service.AiMoveGenerator;
import hu.nye.progtech.rushhour.service.BoardUpdater;
import hu.nye.progtech.rushhour.service.DefaultBoardFactory;
import hu.nye.progtech.rushhour.service.Game;
import hu.nye.progtech.rushhour.service.MoveValidator;
import hu.nye.progtech.rushhour.service.WinChecker;
import hu.nye.progtech.rushhour.ui.ConsoleRenderer;
import hu.nye.progtech.rushhour.ui.InputParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;


public class Main {

    public static void main(String[] args) {
        Path initialBoardPath = args.length > 0 ? Path.of(args[0]) : Path.of("board.txt");
        MoveValidator moveValidator = new MoveValidator();
        BoardUpdater boardUpdater = new BoardUpdater(moveValidator);
        BoardFileHandler boardFileHandler = new BoardFileHandler();
        XmlGameRepository xmlGameRepository = new XmlGameRepository();
        JdbcHighScoreRepository highScoreRepository = new JdbcHighScoreRepository();
        ConsoleRenderer renderer = new ConsoleRenderer();
        InputParser inputParser = new InputParser();

        CommandHandler commandHandler = new CommandHandler(
                List.of(
                        new HelpCommand(System.out),
                        new ScoresCommand(highScoreRepository, renderer, System.out),
                        new SaveTxtCommand(boardFileHandler, System.out),
                        new LoadTxtCommand(boardFileHandler, System.out),
                        new SaveXmlCommand(xmlGameRepository, System.out),
                        new LoadXmlCommand(xmlGameRepository, System.out),
                        new ExitCommand(System.out),
                        new MoveCommand(inputParser, boardUpdater, System.out)),
                System.out);

        Game game = new Game(
                new DefaultBoardFactory(),
                boardUpdater,
                new WinChecker(),
                new AiMoveGenerator(moveValidator, new Random()),
                boardFileHandler,
                highScoreRepository,
                renderer,
                commandHandler,
                new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                System.out,
                initialBoardPath);
        game.start();
    }
}