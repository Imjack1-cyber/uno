# UNO Technical Drawup

This document describes the current CLI UNO game flow, including the major method calls, state changes, and validation checks.

## High-Level Architecture

```mermaid
flowchart TD
    Uno[Uno.main] --> ParseArgs[parsePlayerSetup(args)]
    ParseArgs -->|valid or default| CreateGame[GameController.createGameWithPlayers]
    ParseArgs -->|invalid| Usage[printUsage and exit]
    CreateGame --> Game[Game model]
    Uno --> Service[GameService]
    Uno --> Controller[GameController]
    Controller --> Start[startGame]
    Start --> Init[GameService.initializeGame]
    Start --> Loop[Main game loop]
    Loop --> View[CLIView display methods]
    Loop --> Human[handleHumanTurn]
    Loop --> AI[handleAITurn]
    Human --> Service
    AI --> Service
    Service --> Game
```

The project separates responsibilities like this:

- `Uno`: application entry point and CLI argument parsing.
- `GameController`: turn orchestration, human input, AI turn control.
- `GameService`: game rules, card validation calls, action effects, AI decisions.
- `Game`: mutable game state, including players, deck, discard pile, current turn, direction, pending draw count, and chosen wild color.
- `CLIView`: terminal output and prompts.
- `CardValidationService`: checks whether a card can be legally played.
- `Player` and `Card`: domain models for hands and cards.

## Startup Flow

```mermaid
flowchart TD
    A[Uno.main(args)] --> B[parsePlayerSetup(args)]
    B --> C{args length}
    C -->|0| D[Use defaults: 2 humans, 1 AI]
    C -->|2| E[Parse humanPlayers and aiPlayers]
    C -->|other| F[Invalid]
    E --> G{both integers and >= 0?}
    G -->|no| F
    G -->|yes| H{human + ai >= 2?}
    H -->|no| F
    H -->|yes| I[Create PlayerSetup]
    F --> J[printUsage and return]
    D --> K[GameController.createGameWithPlayers]
    I --> K
    K --> L[new Game(players)]
    L --> M[new GameService]
    M --> N[new GameController]
    N --> O[gameController.startGame]
```

`Uno.main` accepts either no arguments or exactly two arguments:

```text
java -jar uno-game.jar <humanPlayers> <aiPlayers>
```

Invalid arguments stop the application before game setup begins.

## Game Initialization

```mermaid
flowchart TD
    A[GameController.startGame] --> B[CLIView.displayWelcome]
    B --> C[GameService.initializeGame]
    C --> D[createAndShuffleDeck]
    D --> E[Add cards to Game deck]
    E --> F[Deal 7 cards to each player]
    F --> G[Draw first discard card]
    G --> H[game.setStatus(IN_PROGRESS)]
    H --> I[Enter main game loop]
```

`GameService.createAndShuffleDeck()` builds:

- colored number cards for `red`, `green`, `blue`, `yellow`;
- action cards: `skip`, `reverse`, `draw_two`;
- special cards: `wild`, `wild_four`.

Each `Card` has:

- `color`: `red`, `green`, `blue`, `yellow`, or `special`;
- `value`: number, action name, `wild`, or `wild_four`.

## Main Turn Loop

```mermaid
flowchart TD
    A[startGame loop] --> B{GameService.isGameOver(game)?}
    B -->|yes| C[CLIView.displayWinner]
    B -->|no| D[CLIView.displayBoard]
    D --> E[game.getCurrentPlayer]
    E --> F{currentPlayer.isHuman?}
    F -->|yes| G[handleHumanTurn]
    F -->|no| H[handleAITurn]
    G --> I[CLIView.clearScreen]
    H --> I
    I --> B
```

The game ends when `GameService.isGameOver(game)` sees a non-null winner. A winner is set in `GameService.playCard()` when the current player has no cards after playing.

## Human Turn Flow

```mermaid
flowchart TD
    A[handleHumanTurn] --> B[displayPlayerHand]
    B --> C[displayPlayerPrompt]
    C --> D[Read scanner input]
    D --> E{input}
    E -->|h| B
    E -->|b| F[displayBoard] --> B
    E -->|d| G[GameService.drawForTurn]
    G --> H[Display draw count]
    H --> I[displayActiveWildFourColor]
    I --> J[displayPlayerHand]
    J --> K[Turn complete]
    E -->|number| L[Parse card index]
    E -->|invalid text| M[displayError] --> B
    L --> N{index in hand and card is wild?}
    N -->|yes| O[promptHumanForWildColor]
    N -->|no| P[chosenColor = null]
    O --> Q[GameService.playCard]
    P --> Q
    Q --> R{playCard success?}
    R -->|yes| K
    R -->|no| M
```

Checks performed during human input:

- command must be `h`, `b`, `d`, or a card index;
- card index must parse as an integer;
- if the selected card is wild, the player must choose `red`, `green`, `blue`, or `yellow`;
- final play legality is handled by `GameService.playCard()`.

## AI Turn Flow

```mermaid
flowchart TD
    A[handleAITurn] --> B[GameService.getAIMove]
    B --> C{moveIndex == -1?}
    C -->|yes| D[GameService.drawForTurn]
    D --> E[Display draw count]
    E --> F[displayActiveWildFourColor]
    F --> G[Turn complete]
    C -->|no| H[Get selected card from hand]
    H --> I{card.isWild?}
    I -->|yes| J[GameService.getAIWildCardColor(player)]
    I -->|no| K[chosenColor = null]
    J --> L[GameService.playCard]
    K --> L
    L --> M{success?}
    M -->|yes and wild| N[Display card and chosen color]
    M -->|yes and non-wild| O[Display played card message]
    N --> G
    O --> G
```

`GameService.getAIMove()`:

1. gets playable cards from `Player.getPlayableCards(topCard, chosenWildColor)`;
2. if pending draws exist, filters playable cards down to stackable draw cards only;
3. returns `-1` if no playable card remains;
4. otherwise chooses a random playable card and returns its hand index.

When the AI plays a wild card, `getAIWildCardColor(Player)` chooses the color the AI has most of in its hand. Ties are random. If the AI has no colored cards, it chooses a random valid color.

## Playing A Card

```mermaid
flowchart TD
    A[GameService.playCard(game, cardIndex, chosenColor)] --> B[Get currentPlayer and hand]
    B --> C{cardIndex valid?}
    C -->|no| X[return false]
    C -->|yes| D[cardToPlay = hand.get(cardIndex)]
    D --> E{card is wild and chosenColor invalid?}
    E -->|yes| X
    E -->|no| F{pendingDrawCount > 0?}
    F -->|yes| G{card is draw_two or wild_four?}
    G -->|no| H[drawForTurn currentPlayer]
    H --> I[return true]
    G -->|yes| J[Continue validation]
    F -->|no| J
    J --> K[CardValidationService.isPlayable]
    K --> L{playable?}
    L -->|no| X
    L -->|yes| M[currentPlayer.playCard]
    M --> N[game.addCardToDiscardPile]
    N --> O{played card is wild?}
    O -->|yes| P[game.setChosenWildColor]
    O -->|no| Q[game.setChosenWildColor null]
    P --> R{player has no cards?}
    Q --> R
    R -->|yes| S[Set winner and FINISHED]
    R -->|no| T{action card or wild_four?}
    T -->|yes| U[handleActionCard]
    T -->|no| V[game.nextTurn]
    U --> W[Set WAITING_FOR_INPUT and return true]
    V --> W
    S --> Y[return true]
```

Important checks:

- invalid hand index returns `false`;
- wild cards require a valid chosen color before the hand is mutated;
- during pending draw penalties, only `draw_two` and `wild_four` can be played;
- non-draw cards attempted during a pending draw force the player to draw the full penalty;
- normal playability is delegated to `CardValidationService.isPlayable()`.

## Card Validation

```mermaid
flowchart TD
    A[CardValidationService.isPlayable] --> B{cardToPlay or topCard null?}
    B -->|yes| C[false]
    B -->|no| D{cardToPlay.isWild?}
    D -->|yes| E[true]
    D -->|no| F{chosenWildColor != null?}
    F -->|yes| G{return card color == chosenWildColor}
    F -->|no| H{topCard.isWild?}
    H -->|yes| E
    H -->|no| I{same color?}
    I -->|yes| E
    I -->|no| J{same value?}
    J -->|yes| E
    J -->|no| C
```

This means a chosen wild color overrides normal matching until a non-wild card is played. When a non-wild card is successfully played, `GameService.playCard()` clears `chosenWildColor`.

## Draw And Pending Draw Flow

```mermaid
flowchart TD
    A[draw_two or wild_four played] --> B[handleActionCard]
    B --> C{action}
    C -->|draw_two| D[game.addPendingDraw(2)]
    C -->|wild_four| E[game.addPendingDraw(4)]
    D --> F[game.nextTurn]
    E --> F
    F --> G[Next player must respond]
    G --> H{plays draw_two or wild_four?}
    H -->|yes| A
    H -->|no, chooses draw| I[drawForTurn]
    H -->|no, tries non-draw card| I
    I --> J[cardsToDraw = pendingDrawCount]
    J --> K[drawCards]
    K --> L[game.clearPendingDraw]
    L --> M[game.nextTurn]
```

`GameService.drawForTurn()` is the turn-level draw method:

- if `pendingDrawCount > 0`, draw all pending cards;
- otherwise draw 1 card;
- clear pending draws after a penalty draw;
- advance the turn exactly once;
- return the number of cards requested for display.

`GameService.drawCards()` is the low-level draw method:

- loops `count` times;
- reshuffles the discard pile into the deck if the deck is empty;
- draws from `Game.drawCardFromDeck()`;
- adds the drawn card to the player hand.

## Action Card Effects

```mermaid
flowchart TD
    A[handleActionCard] --> B{card value}
    B -->|skip| C[getNextPlayerIndex]
    C --> D[game.nextTurn twice]
    B -->|reverse| E{players.size == 2?}
    E -->|yes| F[game.nextTurn]
    E -->|no| G[game.reverseTurnOrder]
    G --> H[game.nextTurn]
    B -->|draw_two| I[addPendingDraw 2]
    I --> J[game.nextTurn]
    B -->|wild_four| K[addPendingDraw 4]
    K --> J
```

`skip` jumps over the next player. `reverse` flips `turnDirection`, except in a two-player game where it acts like skip. Draw cards do not immediately draw cards; they build `pendingDrawCount` and move to the next player.

## Wild Color Display

```mermaid
flowchart TD
    A[Wild card played] --> B[chosenWildColor stored in Game]
    B --> C[CLIView.displayBoard]
    C --> D{top card is wild and chosen color exists?}
    D -->|yes| E[Display WILD or WILD_FOUR with color]
    D -->|no| F[Display normal card]
    B --> G{wild_four penalty draw happens?}
    G -->|yes| H[displayActiveWildFourColor]
    H --> I[Print active WILD_FOUR color]
```

The selected wild color remains in `Game.chosenWildColor` while the top discard card is a wild card. It is cleared when a non-wild card is successfully played.
