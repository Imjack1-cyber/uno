package uno.de.model;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collections;

import uno.de.Uno;

public class UnoDeck {
    private static final Logger logger = LogManager.getLogger(UnoDeck.class);

    static ArrayList<String> actionCards = new ArrayList<String>();
    static ArrayList<Integer> numberCards = new ArrayList<Integer>();
    static ArrayList<String> colorCards = new ArrayList<String>();
    static ArrayList<String> wildCards = new ArrayList<String>();

    // Initialize the deck ArrayList to hold the cards in the deck
    public static ArrayList<String> deck = new ArrayList<>();

    void createNumberCards() {
        try {
            // Create ArrayList for the number of a card

            for (int i = 0; i < 10; i++) {
                numberCards.add(i);
            }

            // Log the numberCards ArrayList
            logger.debug("ArrayList numberCards " + numberCards.toString());
        } catch (Exception e) {
            logger.error("An error occurred while creating the number cards: " + e.getMessage());
        }
    }

    void createColors() {
        try {
            // Create ArrayList for the color of a card

            colorCards.add("red");
            colorCards.add("green");
            colorCards.add("blue");
            colorCards.add("yellow");

            logger.debug("ArrayList colorCards " + colorCards.toString());
        } catch (Exception e) {
            logger.error("An error occurred while creating the color cards: " + e.getMessage());
        }
    }

    void createActionCards() {
        try {
            // Create ArrayList for the action cards

            actionCards.add("skip");
            actionCards.add("reverse");
            actionCards.add("draw_two");

            logger.debug("ArrayList actionCards " + actionCards.toString());
        } catch (Exception e) {
            logger.error("An error occurred while creating the action cards: " + e.getMessage());
        }
    }

    void createWildCards() {
        try {
            // Create ArrayList for the wild cards

            deck.add("wild");
            deck.add("wild_four");

            logger.debug("Added wild cards to the deck: ");
        } catch (Exception e) {
            logger.error("An error occurred while creating the wild cards: " + e.getMessage());
        }
    }

    void createNumberCardsWithColors() {
        int index = 0;
        try {
            // Loop through the colorCards and numberCards ArrayLists to create the deck of
            // cards
            for (int i = 0; i < colorCards.size(); i++) {
                // variable i is used for the colorCards ArrayList index
                if (index == 0) {
                    for (int j = 0; j < numberCards.size(); j++) {
                        // variable j is used for the numberCards ArrayList index
                        deck.add(colorCards.get(i) + "" + numberCards.get(j));
                    }
                    logger.debug("created number cards with 0-9 in the deck");

                    index++;
                } else {
                    for (int j = 0; j < numberCards.size(); j++) {
                        // variable j is used for the numberCards ArrayList index
                        deck.add(colorCards.get(i) + "" + numberCards.get(j));
                    }
                    logger.debug("created number cards with 1-9 in the deck");
                }
            }
            logger.debug("created number cards in the deck");
        } catch (Exception e) {
            logger.error("An error occurred while creating the deck: " + e.getMessage());
        }
    }

    void createActionCardsWithColors() {
        try {
            for (int i = 0; i < colorCards.size(); i++) {
                for (int j = 0; j < actionCards.size(); j++) {
                    deck.add(colorCards.get(i) + "" + actionCards.get(j));
                }
            }
            logger.debug("created action cards in the deck");
        } catch (Exception e) {
            logger.error("An error occurred while creating the action cards in the deck: " + e.getMessage());
        }
    }

    void removeDoubleZeros() {
        try {
            // Remove the second "0" card for each color
            for (String color : colorCards) {
                deck.remove(color + "0");
            }
            logger.debug("Removed double zero cards from the deck");
        } catch (Exception e) {
            logger.error("An error occurred while removing double zero cards from the deck: " + e.getMessage());
        }
    }

    public void createDeck() {

        try {

            createColors();

            createNumberCards();
            createActionCards();

            createNumberCardsWithColors();
            createNumberCardsWithColors();

            createActionCardsWithColors();
            createActionCardsWithColors();
            
            for (int i = 0; i < 4; i++) {
                createWildCards();
            }

            removeDoubleZeros();
        } catch (Exception e) {
            logger.error("An error occurred while creating the deck: " + e.getMessage());
        }

        logger.debug("ArrayList deck: \n" + deck.toString());
    }

    public static void shuffleDeck() {
        try {
            Collections.shuffle(deck);
            logger.info("The deck has been shuffled.");
            logger.debug("Shuffled deck: \n" + deck.toString());
        } catch (Exception e) {
            logger.error("An error occurred while shuffling the deck: " + e.getMessage());
        }
    }
}
