package uno.de.model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collections;

import uno.de.Uno;
import uno.de.model.UnoDeck; 

public class GameDeck {

    private static final Logger logger = LogManager.getLogger(GameDeck.class);

    public static ArrayList<String> gameDeck = new ArrayList<String>();

    public void drawCard() {
        String drawnCard = UnoDeck.deck.remove(0); // Remove the top card from the deck
        gameDeck.add(drawnCard); // Add the drawn card to the game's deck
        logger.info("Drawn card: " + drawnCard);
    }

    public static void shuffleDeck() {
        try {
            logger.debug("Deck before shuffling: (" + gameDeck.size() + ") \n" + gameDeck.toString());
            Collections.shuffle(gameDeck);
            logger.debug("Shuffled deck: (" + gameDeck.size() + ") \n" + gameDeck.toString());
            UnoDeck.deck.addAll(gameDeck);
            gameDeck.clear();
            drawCard();
            logger.info("The deck has been shuffled"); 
        } catch (Exception e) {
            logger.error("An error occurred while shuffling the deck: " + e.getMessage());
        }
    }

    public void showTopCard() {
        if (!gameDeck.isEmpty()) {
            String topCard = gameDeck.get(gameDeck.size() - 1); // Get the top card from the game's deck
            logger.info("Top card on the game deck: " + topCard);
        } else {
            logger.info("The game deck is empty.");
        }
    }

    public String getTopCard() {
        if (!gameDeck.isEmpty()) {
            String topCard = gameDeck.get(gameDeck.size() - 1); // Get the top card from the game's deck
            logger.info("Top card on the game deck: " + topCard);
            return topCard;
        } else {
            logger.info("The game deck is empty.");
            return null; 
        }
    }
}
