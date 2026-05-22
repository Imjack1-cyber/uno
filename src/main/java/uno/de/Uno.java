package uno.de;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import uno.de.model.UnoDeck;

public class Uno {
    private static final Logger logger = LogManager.getLogger(Uno.class);
    public static void main(String[] args) {
        UnoDeck unoDeck = new UnoDeck();
        unoDeck.createDeck();

        logger.info("Uno deck created successfully!");

        
    }
}
