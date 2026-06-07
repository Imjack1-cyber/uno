package uno.de;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import uno.de.controller.GameController;
import uno.de.model.Game;
import uno.de.service.GameService;

public class Uno {
    private static final Logger logger = LogManager.getLogger(Uno.class);
    
    public static void main(String[] args) {
        logger.info("Starting Uno Game...");
        
        // Create a game with 2 human players and 1 AI player
        Game game = GameController.createGameWithPlayers(2, 1);
        
        // Create service and controller
        GameService gameService = new GameService();
        GameController gameController = new GameController(game, gameService);
        
        // Start the game
        gameController.startGame();
        
        logger.info("Game ended");
    }
}
