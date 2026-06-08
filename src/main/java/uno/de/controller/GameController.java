package uno.de.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import uno.de.model.Card;
import uno.de.model.Game;
import uno.de.model.Player;
import uno.de.service.GameService;
import uno.de.view.CLIView;

/**
 * Controls the game flow and handles user input.
 * Acts as the main orchestrator between model, service, and view layers.
 */
public class GameController {
    private static final Logger logger = LogManager.getLogger(GameController.class);

    private final Game game;
    private final GameService gameService;
    private final Scanner scanner;

    /**
     * Creates a new GameController.
     * 
     * @param game the Game instance to control
     * @param gameService the GameService for game logic
     */
    public GameController(Game game, GameService gameService) {
        this.game = game;
        this.gameService = gameService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Starts the game and manages the main game loop.
     */
    public void startGame() {
        CLIView.displayWelcome();
        
        // Initialize the game
        gameService.initializeGame(game, game.getPlayers().size(), 0);
        
        // Main game loop
        while (!gameService.isGameOver(game)) {
            CLIView.displayBoard(game);
            
            Player currentPlayer = game.getCurrentPlayer();
            
            if (currentPlayer.isHuman()) {
                handleHumanTurn(currentPlayer);
            } else {
                handleAITurn(currentPlayer);
                // Give a brief pause so AI moves aren't too instant
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            // Clear screen after each turn
            CLIView.clearScreen();
        }
        
        // Game over
        Player winner = gameService.getWinner(game);
        CLIView.displayWinner(winner);
        scanner.close();
    }

    /**
     * Handles a human player's turn.
     * Loops until the player makes a valid move.
     * 
     * @param player the human player
     */
    private void handleHumanTurn(Player player) {
        boolean validMove = false;
        
        while (!validMove) {
            CLIView.displayPlayerHand(player);
            CLIView.displayPlayerPrompt(player, game);
            
            String input = scanner.nextLine().trim().toLowerCase();
            
            if (input.equals("h")) {
                // Show hand again (loop continues)
                continue;
            } else if (input.equals("b")) {
                // Show board again
                CLIView.displayBoard(game);
                continue;
            } else if (input.equals("d")) {
                int cardsDrawn = gameService.drawForTurn(game, player);
                CLIView.displayMessage(player.getName() + " drew " + cardsDrawn + cardCountLabel(cardsDrawn) + ".");
                CLIView.displayActiveWildFourColor(game);
                CLIView.displayPlayerHand(player);
                validMove = true;
            } else {
                // Try to play a card
                try {
                    int cardIndex = Integer.parseInt(input);
                    String chosenColor = null;
                    
                    // Check if the card to play is a wild card
                    if (cardIndex >= 0 && cardIndex < player.getHand().size()) {
                        Card cardToPlay = player.getHand().get(cardIndex);
                        if (cardToPlay.isWild()) {
                            // Prompt for color choice
                            chosenColor = promptHumanForWildColor();
                        }
                    }
                    
                    if (gameService.playCard(game, cardIndex, chosenColor)) {
                        CLIView.displayMessage(player.getName() + " played a card!");
                        validMove = true;
                    } else {
                        CLIView.displayError("Invalid card choice. Please try again.");
                    }
                } catch (NumberFormatException e) {
                    CLIView.displayError("Invalid input. Please enter a card number, 'd' to draw, 'h' for hand, or 'b' for board.");
                }
            }
        }
    }

    /**
     * Handles an AI player's turn.
     * 
     * @param player the AI player
     */
    private void handleAITurn(Player player) {
        CLIView.displayTurnMessage(player, "AI is thinking...");
        
        int moveIndex = gameService.getAIMove(game, player);
        
        if (moveIndex == -1) {
            int cardsDrawn = gameService.drawForTurn(game, player);
            CLIView.displayTurnMessage(player, "drew " + cardsDrawn + cardCountLabel(cardsDrawn) + ".");
            CLIView.displayActiveWildFourColor(game);
        } else {
            // AI plays a card
            String chosenColor = null;
            Card cardToPlay = null;
            
            // Check if the card to play is a wild card
            if (moveIndex >= 0 && moveIndex < player.getHand().size()) {
                cardToPlay = player.getHand().get(moveIndex);
                if (cardToPlay.isWild()) {
                    chosenColor = gameService.getAIWildCardColor(player);
                }
            }
            
            if (gameService.playCard(game, moveIndex, chosenColor)) {
                if (cardToPlay != null && cardToPlay.isWild()) {
                    CLIView.displayTurnMessage(player, "played " + cardToPlay.getValue().toUpperCase() +
                            " and chose " + chosenColor.toUpperCase() + ".");
                } else {
                    CLIView.displayTurnMessage(player, "played a card.");
                }
            }
        }
    }

    /**
     * Prompts a human player to choose a color for a wild card.
     * 
     * @return the chosen color (red, green, blue, or yellow)
     */
    private String promptHumanForWildColor() {
        while (true) {
            CLIView.promptColorChoice();
            String input = scanner.nextLine().trim().toLowerCase();
            
            switch (input) {
                case "1":
                case "red":
                    return "red";
                case "2":
                case "green":
                    return "green";
                case "3":
                case "blue":
                    return "blue";
                case "4":
                case "yellow":
                    return "yellow";
                default:
                    CLIView.displayError("Invalid color choice. Please enter 1-4 or a color name.");
            }
        }
    }

    private String cardCountLabel(int count) {
        return count == 1 ? " card" : " cards";
    }

    /**
     * Creates a new game with specified player setup.
     * 
     * @param humanCount number of human players
     * @param aiCount number of AI players
     * @return a Game instance with players initialized
     */
    public static Game createGameWithPlayers(int humanCount, int aiCount) {
        List<Player> players = new ArrayList<>();
        
        // Add human players
        for (int i = 1; i <= humanCount; i++) {
            players.add(new Player("Player " + i, true));
        }
        
        // Add AI players
        for (int i = 1; i <= aiCount; i++) {
            players.add(new Player("AI " + i, false));
        }
        
        return new Game(players);
    }
}
