package uno.de.view;

import java.util.List;

import uno.de.model.Card;
import uno.de.model.Game;
import uno.de.model.Player;

/**
 * Handles all CLI output and display for the Uno game.
 * All methods are static for easy access from the game controller.
 */
public class CLIView {

    private static final String SEPARATOR = "=".repeat(60);
    private static final String DIVIDER = "-".repeat(60);

    /**
     * Displays the current game board state.
     */
    public static void displayBoard(Game game) {
        System.out.println("\n" + SEPARATOR);
        System.out.println("CURRENT GAME STATE");
        System.out.println(SEPARATOR);
        
        Player currentPlayer = game.getCurrentPlayer();
        Card topCard = game.getTopCard();
        
        // Display all players and their hand sizes
        System.out.println("\nPlayers:");
        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player p = players.get(i);
            String indicator = (i == game.getCurrentPlayerIndex()) ? " ← CURRENT PLAYER" : "";
            System.out.println("  " + (i + 1) + ". " + p.getName() + " - " + p.getHandSize() + " cards" + indicator);
        }
        
        // Display top card
        System.out.println("\nTop Card on Discard Pile: ");
        if (topCard != null) {
            displayTopCard(topCard, game.getChosenWildColor());
        } else {
            System.out.println("  [EMPTY]");
        }
        
        System.out.println("\nDeck remaining: " + game.getDeck().size() + " cards");
        
        // Display pending draw count if any
        if (game.getPendingDrawCount() > 0) {
            System.out.println("⚠ PENDING DRAWS: " + game.getPendingDrawCount() + " cards");
        }
        
        System.out.println(SEPARATOR + "\n");
    }

    /**
     * Displays a player's hand with card indices.
     */
    public static void displayPlayerHand(Player player) {
        System.out.println("\n" + DIVIDER);
        System.out.println(player.getName() + "'s Hand (" + player.getHandSize() + " cards):");
        System.out.println(DIVIDER);
        
        List<Card> hand = player.getHand();
        if (hand.isEmpty()) {
            System.out.println("  [No cards - You win!]");
        } else {
            for (int i = 0; i < hand.size(); i++) {
                System.out.print("  [" + i + "] ");
                displayCard(hand.get(i));
            }
        }
        System.out.println(DIVIDER + "\n");
    }

    /**
     * Displays a single card in a readable format.
     */
    private static void displayCard(Card card) {
        String color = card.getColor();
        String value = card.getValue();
        
        // Format: color_value (e.g., "red_5", "blue_skip", "special_wild")
        if (color.equals("special")) {
            System.out.println(value.toUpperCase());
        } else {
            System.out.println(color.toUpperCase() + " " + value.toUpperCase());
        }
    }

    /**
     * Displays the top discard card, including the chosen color for played wild cards.
     */
    private static void displayTopCard(Card card, String chosenWildColor) {
        if (card.isWild() && chosenWildColor != null && !chosenWildColor.isEmpty()) {
            System.out.println(card.getValue().toUpperCase() + " (color: " + chosenWildColor.toUpperCase() + ")");
        } else {
            displayCard(card);
        }
    }

    /**
     * Displays a message to the player.
     */
    public static void displayMessage(String message) {
        System.out.println(message);
    }

    /**
     * Displays the active chosen color if the top card is a WILD_FOUR.
     */
    public static void displayActiveWildFourColor(Game game) {
        Card topCard = game.getTopCard();
        String chosenWildColor = game.getChosenWildColor();

        if (topCard != null && topCard.getValue().equals("wild_four") &&
                chosenWildColor != null && !chosenWildColor.isEmpty()) {
            System.out.println("Active WILD_FOUR color: " + chosenWildColor.toUpperCase());
        }
    }

    /**
     * Displays an error message.
     */
    public static void displayError(String message) {
        System.out.println("[ERROR] " + message);
    }

    /**
     * Displays a warning message.
     */
    public static void displayWarning(String message) {
        System.out.println("[WARNING] " + message);
    }

    /**
     * Displays the game winner.
     */
    public static void displayWinner(Player winner) {
        System.out.println("\n" + SEPARATOR);
        System.out.println("🎉 " + winner.getName() + " WINS! 🎉");
        System.out.println(SEPARATOR + "\n");
    }

    /**
     * Displays the game title and instructions.
     */
    public static void displayWelcome() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("WELCOME TO UNO");
        System.out.println(SEPARATOR);
        System.out.println("Instructions:");
        System.out.println("- Match the top card by color or number");
        System.out.println("- If you can't play, draw a card");
        System.out.println("- First player to empty their hand wins!");
        System.out.println("- Action cards: SKIP (skip next player), REVERSE (reverse direction), DRAW_TWO (next draws 2)");
        System.out.println("- Wild cards: Play any card and choose a color");
        System.out.println(SEPARATOR + "\n");
    }

    /**
     * Displays a prompt for human player input.
     */
    public static void displayPlayerPrompt(Player currentPlayer, Game game) {
        List<Card> hand = currentPlayer.getHand();
        System.out.println("\n" + currentPlayer.getName() + "'s Turn!");
        System.out.println("Choose an action:");
        System.out.println("  [0-" + (hand.size() - 1) + "] Play a card");
        System.out.println("  [d] Draw a card");
        System.out.println("  [h] Show hand");
        System.out.println("  [b] Show board");
        System.out.print("> ");
    }

    /**
     * Displays action messages during gameplay.
     */
    public static void displayTurnMessage(Player player, String action) {
        System.out.println("\n" + player.getName() + ": " + action);
    }

    /**
     * Prompts for a color choice (for wild cards).
     */
    public static void promptColorChoice() {
        System.out.println("Choose a color for the wild card:");
        System.out.println("  [1] Red");
        System.out.println("  [2] Green");
        System.out.println("  [3] Blue");
        System.out.println("  [4] Yellow");
        System.out.print("> ");
    }

    /**
     * Clears the terminal screen.
     */
    public static void clearScreen() {
        try {
            // Works on Windows, Mac, and Linux
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            // If clear fails, just print newlines as fallback
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
}
