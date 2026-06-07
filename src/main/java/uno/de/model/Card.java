package uno.de.model;

import java.util.Objects;

/**
 * Represents a single Uno card with color and value.
 * Cards are immutable.
 */
public class Card {
    private final String color;
    private final String value;

    /**
     * Creates a new Card.
     * 
     * @param color the color of the card (red, green, blue, yellow, or special for wild cards)
     * @param value the value of the card (0-9, skip, reverse, draw_two, wild, wild_four)
     */
    public Card(String color, String value) {
        this.color = color;
        this.value = value;
    }

    public String getColor() {
        return color;
    }

    public String getValue() {
        return value;
    }

    /**
     * Checks if this card is a wild card.
     */
    public boolean isWild() {
        return value.contains("wild");
    }

    /**
     * Checks if this card is an action card.
     */
    public boolean isActionCard() {
        return value.equals("skip") || value.equals("reverse") || value.equals("draw_two");
    }

    /**
     * Checks if this card is a number card (0-9).
     */
    public boolean isNumberCard() {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return color + "_" + value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return Objects.equals(color, card.color) && Objects.equals(value, card.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, value);
    }
}
