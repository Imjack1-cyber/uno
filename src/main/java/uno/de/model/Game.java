package uno.de.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Represents the state and core data of a Uno game.
 * This is a data holder for game state; logic is handled by GameService.
 */
public class Game {
    private static final Logger logger = LogManager.getLogger(Game.class);

    private final List<Player> players;
    private final List<Card> deck;
    private final List<Card> discardPile;
    private int currentPlayerIndex;
    private int turnDirection; // 1 for forward, -1 for reverse
    private GameStatus status;
    private Player winner;
    private String chosenWildColor; // Color chosen when a wild card is played
    private int pendingDrawCount; // Accumulated draw cards waiting for next player

    /**
     * Creates a new Game with the given players.
     * 
     * @param players the list of players
     */
    public Game(List<Player> players) {
        this.players = new ArrayList<>(players);
        this.deck = new ArrayList<>();
        this.discardPile = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.turnDirection = 1;
        this.status = GameStatus.SETUP;
        this.winner = null;
        this.chosenWildColor = null;
        this.pendingDrawCount = 0;
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int index) {
        this.currentPlayerIndex = index;
    }

    public List<Card> getDeck() {
        return new ArrayList<>(deck);
    }

    public void addCardToDeck(Card card) {
        deck.add(card);
    }

    public void addCardsToDeck(List<Card> cards) {
        deck.addAll(cards);
    }

    public Card drawCardFromDeck() {
        if (!deck.isEmpty()) {
            return deck.remove(0);
        }
        return null;
    }

    public boolean isDeckEmpty() {
        return deck.isEmpty();
    }

    public List<Card> getDiscardPile() {
        return new ArrayList<>(discardPile);
    }

    public void addCardToDiscardPile(Card card) {
        discardPile.add(card);
    }

    public Card getTopCard() {
        if (!discardPile.isEmpty()) {
            return discardPile.get(discardPile.size() - 1);
        }
        return null;
    }

    /**
     * Reshuffles the discard pile back into the deck, keeping the top card in discard.
     */
    public void reshuffleDeck() {
        if (discardPile.size() > 1) {
            Card topCard = discardPile.remove(discardPile.size() - 1);
            deck.addAll(discardPile);
            discardPile.clear();
            Collections.shuffle(deck);
            discardPile.add(topCard);
            logger.info("Deck reshuffled with " + deck.size() + " cards");
        }
    }

    public int getTurnDirection() {
        return turnDirection;
    }

    public void setTurnDirection(int direction) {
        this.turnDirection = direction;
    }

    public void reverseTurnOrder() {
        turnDirection = -turnDirection;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public Player getWinner() {
        return winner;
    }

    public void setWinner(Player player) {
        this.winner = player;
    }

    /**
     * Advances to the next player's turn, respecting turn direction and wrapping around.
     */
    public void nextTurn() {
        currentPlayerIndex = (currentPlayerIndex + turnDirection + players.size()) % players.size();
    }

    /**
     * Gets the next player index without modifying current state.
     */
    public int getNextPlayerIndex() {
        return (currentPlayerIndex + turnDirection + players.size()) % players.size();
    }

    public String getChosenWildColor() {
        return chosenWildColor;
    }

    public void setChosenWildColor(String color) {
        this.chosenWildColor = color;
    }

    public int getPendingDrawCount() {
        return pendingDrawCount;
    }

    public void setPendingDrawCount(int count) {
        this.pendingDrawCount = count;
    }

    public void addPendingDraw(int count) {
        this.pendingDrawCount += count;
    }

    public void clearPendingDraw() {
        this.pendingDrawCount = 0;
    }
}
