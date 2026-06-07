package uno.de.service;

import uno.de.model.Card;

/**
 * Service for validating card plays in Uno.
 * Determines if a card can be played against the top card.
 */
public class CardValidationService {

    /**
     * Checks if a card can be played against the top card on the discard pile.
     * A card is playable if:
     * - It's a wild card
     * - It matches the top card's color
     * - It matches the top card's value (number or action)
     * - If a wild card was just played, it matches the chosen color
     * 
     * @param cardToPlay the card being played
     * @param topCard the current top card on the discard pile
     * @param chosenWildColor the color chosen after a wild card was played (null if none)
     * @return true if the card is playable, false otherwise
     */
    public static boolean isPlayable(Card cardToPlay, Card topCard, String chosenWildColor) {
        if (cardToPlay == null || topCard == null) {
            return false;
        }

        // Wild cards are always playable
        if (cardToPlay.isWild()) {
            return true;
        }

        // If a wild card was just played, match the chosen color
        if (chosenWildColor != null) {
            return cardToPlay.getColor().equals(chosenWildColor);
        }

        // If top card is wild (but no color was chosen yet - shouldn't happen in normal play)
        if (topCard.isWild()) {
            return true;
        }

        // Match by color
        if (cardToPlay.getColor().equals(topCard.getColor())) {
            return true;
        }

        // Match by value (number, action card, or wild)
        if (cardToPlay.getValue().equals(topCard.getValue())) {
            return true;
        }

        return false;
    }

    /**
     * Checks if a player has any playable cards in their hand.
     * 
     * @param playerCards the cards in the player's hand
     * @param topCard the current top card on the discard pile
     * @param chosenWildColor the color chosen after a wild card was played (null if none)
     * @return true if player has at least one playable card
     */
    public static boolean hasPlayableCard(java.util.List<Card> playerCards, Card topCard, String chosenWildColor) {
        for (Card card : playerCards) {
            if (isPlayable(card, topCard, chosenWildColor)) {
                return true;
            }
        }
        return false;
    }
}
