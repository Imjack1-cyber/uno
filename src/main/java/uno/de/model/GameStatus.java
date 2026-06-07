package uno.de.model;

/**
 * Enum representing the current state of a game.
 */
public enum GameStatus {
    SETUP,          // Game is being initialized
    IN_PROGRESS,    // Game is actively being played
    WAITING_FOR_INPUT, // Waiting for player input
    FINISHED        // Game has ended with a winner
}
