package uno.de.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import uno.de.model.Card;
import uno.de.model.Game;
import uno.de.model.GameStatus;
import uno.de.model.Player;

/**
 * Service that orchestrates the game flow and logic.
 * Handles deck initialization, card plays, turn progression, and win conditions.
 */
public class GameService {
    private static final Logger logger = LogManager.getLogger(GameService.class);
    private static final Random random = new Random();
    private static final String[] STANDARD_COLORS = {"red", "green", "blue", "yellow"};

    /**
     * Initializes a new Uno game with the given number of players.
     * Creates the deck, shuffles it, and deals initial hands.
     * 
     * @param game the Game instance to initialize
     * @param humanCount number of human players
     * @param aiCount number of AI players
     */
    public void initializeGame(Game game, int humanCount, int aiCount) {
        logger.info("Initializing game with " + humanCount + " human and " + aiCount + " AI players");
        
        // Create and shuffle deck
        List<Card> deck = createAndShuffleDeck();
        game.addCardsToDeck(deck);
        
        // Deal initial cards to players (7 cards each)
        for (Player player : game.getPlayers()) {
            for (int i = 0; i < 7; i++) {
                Card card = game.drawCardFromDeck();
                if (card != null) {
                    player.addCardToHand(card);
                }
            }
        }
        
        // Draw the first card to the discard pile
        Card firstCard = game.drawCardFromDeck();
        if (firstCard != null) {
            game.addCardToDiscardPile(firstCard);
        }
        
        game.setStatus(GameStatus.IN_PROGRESS);
        logger.info("Game initialized. Starting with " + game.getPlayers().size() + " players");
    }

    /**
     * Creates a standard Uno deck and shuffles it.
     * Standard Uno deck: 4 colors (red, green, blue, yellow), numbers 0-9, action cards, wild cards.
     * 
     * @return a shuffled list of Card objects
     */
    private List<Card> createAndShuffleDeck() {
        List<Card> deck = new ArrayList<>();
        String[] colors = {"red", "green", "blue", "yellow"};
        String[] actionCards = {"skip", "reverse", "draw_two"};
        
        // Number cards (0-9): 0 appears once per color, 1-9 appear twice per color
        for (String color : colors) {
            deck.add(new Card(color, "0"));
            for (int num = 1; num <= 9; num++) {
                deck.add(new Card(color, String.valueOf(num)));
                deck.add(new Card(color, String.valueOf(num)));
            }
        }
        
        // Action cards (skip, reverse, draw_two): 2 per color
        for (String color : colors) {
            for (String action : actionCards) {
                deck.add(new Card(color, action));
                deck.add(new Card(color, action));
            }
        }
        
        // Wild cards: 4 of each
        for (int i = 0; i < 4; i++) {
            deck.add(new Card("special", "wild"));
            deck.add(new Card("special", "wild_four"));
        }
        
        Collections.shuffle(deck);
        logger.info("Created and shuffled deck with " + deck.size() + " cards");
        return deck;
    }

    /**
     * Plays a card from a player's hand to the discard pile.
     * Validates the move, handles action cards, and advances the turn.
     * 
     * @param game the Game instance
     * @param cardIndex the index of the card to play in the player's hand
     * @param chosenColor the color chosen for a wild card (null if not a wild card)
     * @return true if the move was successful, false if invalid
     */
    public boolean playCard(Game game, int cardIndex, String chosenColor) {
        Player currentPlayer = game.getCurrentPlayer();
        List<Card> hand = currentPlayer.getHand();
        
        // Validate card index
        if (cardIndex < 0 || cardIndex >= hand.size()) {
            logger.warn("Invalid card index: " + cardIndex);
            return false;
        }
        
        Card cardToPlay = hand.get(cardIndex);
        Card topCard = game.getTopCard();

        if (cardToPlay.isWild() && !isValidWildColor(chosenColor)) {
            logger.warn("Wild card played but no valid color chosen");
            return false;
        }
        
        // Check if there's a pending draw and player is trying to dodge it with non-draw card
        if (game.getPendingDrawCount() > 0) {
            if (!isDrawCard(cardToPlay)) {
                // Player can't play this card - they must draw the pending cards
                logger.info(currentPlayer.getName() + " cannot dodge draw penalty, must draw " + 
                           game.getPendingDrawCount() + " cards");
                drawForTurn(game, currentPlayer);
                return true; // This is a valid outcome - forced draw and skip turn
            }
        }
        
        // Validate card is playable against top card
        if (!CardValidationService.isPlayable(cardToPlay, topCard, game.getChosenWildColor())) {
            logger.warn("Card " + cardToPlay + " is not playable against " + topCard);
            return false;
        }
        
        // Play the card
        Card playedCard = currentPlayer.playCard(cardIndex);
        game.addCardToDiscardPile(playedCard);
        logger.info(currentPlayer.getName() + " played " + playedCard);
        
        // If a wild card was played, set the chosen color
        if (playedCard.isWild()) {
            game.setChosenWildColor(chosenColor);
            logger.info(currentPlayer.getName() + " chose color: " + chosenColor);
        } else {
            // Non-wild card played, clear the chosen wild color
            game.setChosenWildColor(null);
        }
        
        // Check win condition before advancing turn
        if (!currentPlayer.hasCards()) {
            game.setWinner(currentPlayer);
            game.setStatus(GameStatus.FINISHED);
            logger.info(currentPlayer.getName() + " wins!");
            return true;
        }
        
        // Handle action cards and draw cards (these will advance the turn as needed)
        if (playedCard.isActionCard() || playedCard.getValue().equals("wild_four")) {
            handleActionCard(game, playedCard);
        } else {
            // For non-action cards, just advance to next turn
            game.nextTurn();
        }
        
        game.setStatus(GameStatus.WAITING_FOR_INPUT);
        return true;
    }

    /**
     * Handles the effects of action cards (skip, reverse, draw_two).
     * For draw cards, accumulates the draw count instead of drawing immediately.
     * 
     * @param game the Game instance
     * @param actionCard the action card that was played
     */
    private void handleActionCard(Game game, Card actionCard) {
        List<Player> players = game.getPlayers();
        String action = actionCard.getValue();
        
        if (action.equals("skip")) {
            // Skip the next player by advancing twice
            int skippedPlayerIndex = game.getNextPlayerIndex();
            Player skippedPlayer = players.get(skippedPlayerIndex);
            game.nextTurn();
            game.nextTurn();
            logger.info("Player " + skippedPlayer.getName() + " was skipped");
        } else if (action.equals("reverse")) {
            // Reverse turn direction
            if (players.size() == 2) {
                // In 2-player game, reverse acts like skip
                game.nextTurn();
            } else {
                game.reverseTurnOrder();
                game.nextTurn();
            }
            logger.info("Turn order reversed");
        } else if (action.equals("draw_two")) {
            // Add 2 to the pending draw count (stacking)
            game.addPendingDraw(2);
            game.nextTurn();
            logger.info("DRAW_TWO played: pending draw count is now " + game.getPendingDrawCount());
        } else if (action.equals("wild_four")) {
            // Add 4 to the pending draw count (stacking)
            game.addPendingDraw(4);
            game.nextTurn();
            logger.info("WILD_FOUR played: pending draw count is now " + game.getPendingDrawCount());
        }
    }

    /**
     * Handles a player drawing cards.
     * If the deck is empty, reshuffles the discard pile.
     * 
     * @param game the Game instance
     * @param player the player drawing cards
     * @param count the number of cards to draw
     */
    public void drawCards(Game game, Player player, int count) {
        for (int i = 0; i < count; i++) {
            // Check if deck is empty and reshuffle if needed
            if (game.isDeckEmpty()) {
                game.reshuffleDeck();
            }
            
            Card card = game.drawCardFromDeck();
            if (card != null) {
                player.addCardToHand(card);
                logger.info(player.getName() + " drew a card");
            }
        }
    }

    /**
     * Handles a player's draw action for their turn.
     * Pending draw penalties are drawn in full and cleared; otherwise the player draws one card.
     *
     * @param game the Game instance
     * @param player the player drawing cards
     * @return the number of cards requested for the draw action
     */
    public int drawForTurn(Game game, Player player) {
        int pendingDrawCount = game.getPendingDrawCount();
        int cardsToDraw = pendingDrawCount > 0 ? pendingDrawCount : 1;

        drawCards(game, player, cardsToDraw);

        if (pendingDrawCount > 0) {
            game.clearPendingDraw();
            logger.info(player.getName() + " drew " + cardsToDraw + " pending draw cards");
        }

        game.nextTurn();
        return cardsToDraw;
    }

    /**
     * Gets the AI player's next move.
     * Selects a random playable card, or draws a card if none available.
     * 
     * @param game the Game instance
     * @param player the AI player
     * @return the card index to play, or -1 if the player should draw
     */
    public int getAIMove(Game game, Player player) {
        Card topCard = game.getTopCard();
        List<Card> playableCards = player.getPlayableCards(topCard, game.getChosenWildColor());

        if (game.getPendingDrawCount() > 0) {
            List<Card> stackableDrawCards = new ArrayList<>();
            for (Card card : playableCards) {
                if (isDrawCard(card)) {
                    stackableDrawCards.add(card);
                }
            }
            playableCards = stackableDrawCards;
        }
        
        if (playableCards.isEmpty()) {
            return -1; // Signal to draw
        }
        
        // Pick a random playable card
        Card chosen = playableCards.get(random.nextInt(playableCards.size()));
        List<Card> hand = player.getHand();
        
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).equals(chosen)) {
                return i;
            }
        }
        
        return -1;
    }

    private boolean isDrawCard(Card card) {
        return card.getValue().equals("draw_two") || card.getValue().equals("wild_four");
    }

    private boolean isValidWildColor(String color) {
        if (color == null) {
            return false;
        }

        for (String standardColor : STANDARD_COLORS) {
            if (standardColor.equals(color)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Gets the AI's chosen color for a wild card.
     * Selects the color the AI has most in hand, with random tie-breaking.
     * 
     * @param player the AI player choosing a color
     * @return a color (red, green, blue, or yellow)
     */
    public String getAIWildCardColor(Player player) {
        int highestCount = 0;
        List<String> bestColors = new ArrayList<>();

        for (String color : STANDARD_COLORS) {
            int count = 0;
            for (Card card : player.getHand()) {
                if (color.equals(card.getColor())) {
                    count++;
                }
            }

            if (count > highestCount) {
                highestCount = count;
                bestColors.clear();
                bestColors.add(color);
            } else if (count == highestCount && count > 0) {
                bestColors.add(color);
            }
        }

        if (bestColors.isEmpty()) {
            return getAIWildCardColor();
        }

        return bestColors.get(random.nextInt(bestColors.size()));
    }

    /**
     * Gets a random AI wild-card color.
     *
     * @return a color (red, green, blue, or yellow)
     */
    public String getAIWildCardColor() {
        return STANDARD_COLORS[random.nextInt(STANDARD_COLORS.length)];
    }

    /**
     * Checks if the game is over.
     * 
     * @param game the Game instance
     * @return true if the game has a winner
     */
    public boolean isGameOver(Game game) {
        return game.getWinner() != null;
    }

    /**
     * Gets the game winner, if any.
     * 
     * @param game the Game instance
     * @return the winning Player, or null if game is not over
     */
    public Player getWinner(Game game) {
        return game.getWinner();
    }
}
