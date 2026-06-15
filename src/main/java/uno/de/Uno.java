package uno.de;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import uno.de.controller.GameController;
import uno.de.model.Game;
import uno.de.service.GameService;

public class Uno {
    private static final Logger logger = LogManager.getLogger(Uno.class);
    private static final int DEFAULT_HUMAN_PLAYERS = 2;
    private static final int DEFAULT_AI_PLAYERS = 1;
    
    public static void main(String[] args) {
        logger.info("Starting Uno Game...");

        PlayerSetup playerSetup = parsePlayerSetup(args);
        if (playerSetup == null) {
            printUsage();
            return;
        }
        
        System.out.println("Starting Uno with " + playerSetup.humanPlayers +
                " human player(s) and " + playerSetup.aiPlayers + " AI player(s).");
        logger.info("Configured " + playerSetup.humanPlayers + " human and " +
                playerSetup.aiPlayers + " AI players");

        Game game = GameController.createGameWithPlayers(playerSetup.humanPlayers, playerSetup.aiPlayers);
        
        // Create service and controller
        GameService gameService = new GameService();
        GameController gameController = new GameController(game, gameService);
        
        // Start the game
        gameController.startGame();
        
        logger.info("Game ended");
    }

    private static PlayerSetup parsePlayerSetup(String[] args) {
        if (args.length == 0) {
            return new PlayerSetup(DEFAULT_HUMAN_PLAYERS, DEFAULT_AI_PLAYERS);
        }

        if (args.length != 2) {
            return null;
        }

        try {
            int humanPlayers = Integer.parseInt(args[0]);
            int aiPlayers = Integer.parseInt(args[1]);

            if (humanPlayers < 0 || aiPlayers < 0 || humanPlayers + aiPlayers < 2) {
                return null;
            }

            return new PlayerSetup(humanPlayers, aiPlayers);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void printUsage() {
        System.out.println("Usage: java -jar uno-game.jar <humanPlayers> <aiPlayers>");
        System.out.println("Both values must be non-negative integers, and at least 2 total players are required.");
        System.out.println("If no arguments are provided, the game starts with " + DEFAULT_HUMAN_PLAYERS +
                " human player(s) and " + DEFAULT_AI_PLAYERS + " AI player(s).");
    }

    private static class PlayerSetup {
        private final int humanPlayers;
        private final int aiPlayers;

        private PlayerSetup(int humanPlayers, int aiPlayers) {
            this.humanPlayers = humanPlayers;
            this.aiPlayers = aiPlayers;
        }
    }
}
