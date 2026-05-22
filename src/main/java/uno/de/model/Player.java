package uno.de.model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;

import uno.de.Uno;
import uno.de.model.UnoDeck;
import uno.de.model.GameDeck;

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
        try {
            int i = 0;
            for (String card : playerDeck) {
                System.out.println("Id: " + i + ", Card: " + card);
                i++;
            }
        } catch (Exception e) {
            logger.error("An error occurred while showing the player's cards: " + e.getMessage());
        }
    }

    // Used for human players
    public void drawCard(int number) {
        try {
            for (int i = 0; i < number; i++) {
                if (!UnoDeck.deck.isEmpty()) {
                    String drawnCard = UnoDeck.deck.remove(0); // Remove the top card from the deck
                    playerDeck.add(drawnCard); // Add the drawn card to the player's deck
                    logger.info("You drew a card: " + drawnCard);
                    showCards();
                } else {
                    logger.info("The deck is empty. No more cards to draw. Cards are being reshuffled.");
                    GameDeck.shuffleDeck();
                }
            }
        } catch (Exception e) {
            logger.error("An error occurred while drawing cards: " + e.getMessage());
        }
    }

    // Used for human players
    public void playCard(int cardId) {
        try {
            if (cardId >= 0 && cardId < playerDeck.size()) {
                String playedCard = playerDeck.remove(cardId);
                GameDeck.gameDeck.add(playedCard);
                logger.info("You played: " + playedCard);
                showCards();
            } else {
                logger.warn("Invalid card ID. Please try again.");
            }
        } catch (Exception e) {
            logger.error("An error occurred while playing a card: " + e.getMessage());
        }
    }

    // Used for algorithmic players
    public void playCard(boolean isHuman) {
        try {

            ArrayList<String> playableCards = new ArrayList<String>();
            playableCards.clear();

            if (!playerDeck.isEmpty()) {
                String topCard = GameDeck.gameDeck.getTopCard();
                for (String card : playerDeck) {
                    if (isPlayable(card, topCard)) {
                        playableCards.add(card);
                    }
                }
            } else {
                logger.warn("No cards in hand. Error");
                return;
            }

            if (playableCards.isEmpty()) {
                logger.debug("No playable cards found. Drawing a card...");
                drawCard(1);
                return; 
            }

            int randomIndex = (int) Math.random(playableCards.size());
            String cardToPlay = playableCards.get(randomIndex);
            GameDeck.gameDeck.add(cardToPlay);
            playerDeck.remove(cardToPlay);
        } catch (Exception e) {
            logger.error("An error occurred while playing a card: " + e.getMessage());
        }
    }

    // Helper method
    private boolean isPlayable(String card, String topCard) {
        if (card.equals("wild") || card.equals("wild_four")) {
            return true;
        } else if (card.contains("red") && topCard.contains("red")) {
            return true;
        } else if (card.contains("green") && topCard.contains("green")) {
            return true;
        } else if (card.contains("blue") && topCard.contains("blue")) {
            return true;
        } else if (card.contains("yellow") && topCard.contains("yellow")) {
            return true;
        } else if (card.contains("skip") && topCard.contains("skip")) {
            return true;
        } else if (card.contains("reverse") && topCard.contains("reverse")) {
            return true;
        } else if (card.contains("draw_two") && topCard.contains("draw_two")) {
            return true;
        } else if (card.contains("0") && topCard.contains("0")) {
            return true;
        } else if (card.contains("1") && topCard.contains("1")) {
            return true;
        } else if (card.contains("2") && topCard.contains("2")) {
            return true;
        } else if (card.contains("3") && topCard.contains("3")) {
            return true;
        } else if (card.contains("4") && topCard.contains("4")) {
            return true;
        } else if (card.contains("5") && topCard.contains("5")) {
            return true;
        } else if (card.contains("6") && topCard.contains("6")) {
            return true;
        } else if (card.contains("7") && topCard.contains("7")) {
            return true;
        } else if (card.contains("8") && topCard.contains("8")) {
            return true;
        } else if (card.contains("9") && topCard.contains("9")) {
            return true;
        } else {
            return false;
        }
    }
}
