package uno.de.model;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Represents a player in the Uno game.
 * Each player has their own hand of cards.
 */
public class Player {

    private static final Logger logger = LogManager.getLogger(Player.class);

    private final String name;
    private final boolean isHuman;
    private final List<Card> hand;

    /**
     * Creates a new Player.
     * 
     * @param name the player's name
     * @param isHuman true if human player, false if AI
     */
    public Player(String name, boolean isHuman) {
        this.name = name;
        this.isHuman = isHuman;
        this.hand = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public boolean isHuman() {
        return isHuman;
    }

    public List<Card> getHand() {
        return new ArrayList<>(hand);
    }

    public void addCardToHand(Card card) {
        hand.add(card);
    }

    public void addCardsToHand(List<Card> cards) {
        hand.addAll(cards);
    }

    public Card playCard(int cardIndex) {
        if (cardIndex >= 0 && cardIndex < hand.size()) {
            return hand.remove(cardIndex);
        }
        return null;
    }

    public int getHandSize() {
        return hand.size();
    }

    public boolean hasCards() {
        return !hand.isEmpty();
    }

    /**
     * Gets a list of playable cards from this player's hand.
     * A card is playable if it matches the top card's color, number, or is a wild card.
     * If a wild card was just played, checks against the chosen color.
     */
    public List<Card> getPlayableCards(Card topCard, String chosenWildColor) {
        List<Card> playable = new ArrayList<>();
        if (topCard == null) return playable;

        for (Card card : hand) {
            if (card.isWild()) {
                playable.add(card);
            } else if (chosenWildColor != null) {
                // A wild card was just played, match the chosen color
                if (card.getColor().equals(chosenWildColor)) {
                    playable.add(card);
                }
            } else if (card.getColor().equals(topCard.getColor())) {
                playable.add(card);
            } else if (card.getValue().equals(topCard.getValue())) {
                playable.add(card);
            }
        }
        return playable;
    }

    @Override
    public String toString() {
        return name + (isHuman ? " (Human)" : " (AI)");
    }
}
