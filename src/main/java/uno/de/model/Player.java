package uno.de.model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

public class Player {

    private static final Logger logger = LogManager.getLogger(Player.class);

    private boolean isHuman;

    public Player(boolean isHuman) {
        this.isHuman = isHuman;
    }

    public boolean isHuman() {
        return isHuman;
    }

    public static ArrayList<String> playerDeck = new ArrayList<String>();

    public void showCards() {
        int i = 0; 
        for (String card : playerDeck) {
            System.out.println("Id: " + i + ", Card: " + card);
            i++;
        }
    }

    public void drawCard(int number) {
        for (int i = 0; i < number; i++) {
            if (!UnoDeck.deck.isEmpty()) {
                String drawnCard = UnoDeck.deck.remove(0); // Remove the top card from the deck
                playerDeck.add(drawnCard); // Add the drawn card to the player's deck
                logger.info("You drew a card: " + drawnCard);
                showCards(); 
            } else {
                logger.info("The deck is empty. No more cards to draw. Cards are being reshuffled.");
                UnoDeck.shuffleDeck(); 
            }
        }
    }

    public void playCard(int cardId) {
        if (cardId >= 0 && cardId < playerDeck.size()) {
            String playedCard = playerDeck.remove(cardId); 
            logger.info("You played: " + playedCard);
            showCards();  
        } else {
            logger.warn("Invalid card ID. Please try again.");
        }
    }
}
