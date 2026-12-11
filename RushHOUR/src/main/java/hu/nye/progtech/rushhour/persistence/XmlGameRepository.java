package hu.nye.progtech.rushhour.persistence;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.GameState;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.PlayerType;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class XmlGameRepository {
    private static final Logger LOGGER = LoggerFactory.getLogger(XmlGameRepository.class);
    public void saveGameState(GameState gameState, Path path) throws IOException {
        Objects.requireNonNull(gameState, "GameState must not be null");
        Objects.requireNonNull(path, "Path must not be null");

        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("gameState");
            root.setAttribute("humanPlayerName", gameState.humanPlayerName());
            root.setAttribute("currentPlayer", gameState.currentPlayer().name());
            doc.appendChild(root);

            Board board = gameState.board();
            Element boardEl = doc.createElement("board");
            boardEl.setAttribute("rows", String.valueOf(board.rows()));
            boardEl.setAttribute("cols", String.valueOf(board.cols()));
            root.appendChild(boardEl);

            boardEl.appendChild(createPositionElement(doc, "humanExit", board.humanExit()));
            boardEl.appendChild(createPositionElement(doc, "aiExit", board.aiExit()));

            Element vehiclesEl = doc.createElement("vehicles");
            for (Vehicle vehicle : board.vehicles()) {
                Element vehicleEl = doc.createElement("vehicle");
                vehicleEl.setAttribute("id", String.valueOf(vehicle.id()));
                vehicleEl.setAttribute("row", String.valueOf(vehicle.startPosition().row()));
                vehicleEl.setAttribute("col", String.valueOf(vehicle.startPosition().col()));
                vehicleEl.setAttribute("length", String.valueOf(vehicle.length()));
                vehicleEl.setAttribute("orientation", vehicle.orientation().name());
                vehiclesEl.appendChild(vehicleEl);
            }
            boardEl.appendChild(vehiclesEl);

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(doc), new StreamResult(path.toFile()));
            LOGGER.info("Saved game state to XML file {}", path);
        } catch (ParserConfigurationException | TransformerException e) {
            throw new IOException("Failed to save game state to XML: " + path, e);
        }
    }
    public GameState loadGameState(Path path) throws IOException {
        Objects.requireNonNull(path, "Path must not be null");

        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(path.toFile());
            doc.getDocumentElement().normalize();

            Element root = doc.getDocumentElement();
            String playerName = root.getAttribute("humanPlayerName");
            PlayerType currentPlayer = PlayerType.valueOf(root.getAttribute("currentPlayer"));

            Element boardEl = (Element) root.getElementsByTagName("board").item(0);
            int rows = Integer.parseInt(boardEl.getAttribute("rows"));
            int cols = Integer.parseInt(boardEl.getAttribute("cols"));

            Position humanExit = parsePosition((Element) boardEl.getElementsByTagName("humanExit").item(0));
            Position aiExit = parsePosition((Element) boardEl.getElementsByTagName("aiExit").item(0));

            NodeList vehicleNodes = boardEl.getElementsByTagName("vehicle");
            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 0; i < vehicleNodes.getLength(); i++) {
                Element el = (Element) vehicleNodes.item(i);
                char id = el.getAttribute("id").charAt(0);
                int row = Integer.parseInt(el.getAttribute("row"));
                int col = Integer.parseInt(el.getAttribute("col"));
                int length = Integer.parseInt(el.getAttribute("length"));
                Orientation orientation = Orientation.valueOf(el.getAttribute("orientation"));
                vehicles.add(new Vehicle(id, new Position(row, col), length, orientation));
            }

            Board board = new Board(rows, cols, humanExit, aiExit, vehicles);
            LOGGER.info("Loaded game state from XML file {}", path);
            return new GameState(board, playerName, currentPlayer);
        } catch (ParserConfigurationException | SAXException | IllegalArgumentException
                 | NullPointerException | IndexOutOfBoundsException e) {
            throw new IOException("Failed to load game state from XML: " + path, e);
        }
    }

    private Element createPositionElement(Document doc, String tagName, Position pos) {
        Element element = doc.createElement(tagName);
        element.setAttribute("row", String.valueOf(pos.row()));
        element.setAttribute("col", String.valueOf(pos.col()));
        return element;
    }

    private Position parsePosition(Element element) {
        int row = Integer.parseInt(element.getAttribute("row"));
        int col = Integer.parseInt(element.getAttribute("col"));
        return new Position(row, col);
    }
}
