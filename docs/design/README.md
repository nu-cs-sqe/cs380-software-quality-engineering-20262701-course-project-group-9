# System design

Setup uses separate Java classes for player validation, deck creation, dealing and turn order.

| Class | Responsibility | Collaborators |
| --- | --- | --- |
| PlayerSetup | Enforce player count | None |
| PlayerNames | Check name count, trim/default names | None |
| PlayerInitializer | Create ordered players with unique IDs | PlayerSetup, PlayerNames, Player |
| Player | Store ID, name, alive state, copied initial hand | None |
| DeckSetup | Validate/copy supplied cards | None |
| StandardDeck | Create fresh 42-card Grab & Game inventory | None |
| CardDistribution | Separate special cards, validate inventory, shuffle/deal, assemble pile | PlayerSetup, DeckSetup |
| TurnInitialization | Validate starting index and construct cyclic order | PlayerSetup |
| GameSetup | Coordinate setup and align dealt hands with players | PlayerInitializer, StandardDeck, DeckSetup, CardDistribution, TurnInitialization |

A player's ID and name stay fixed. Drawing, spending or stealing a card changes the hand, and drawing an undefused kitten eliminates the player. The domain uses stable card IDs. The console translates those IDs for display.

## Command-line interface

`Main` starts `ConsoleGame`, which reads input and displays prompts in the selected language. `Game` handles draws, turns, card effects and player elimination. `WinCondition` checks for a sole survivor or a second successful Cat Pair steal.

Detailed designs: [setup](game-setup.md), [turn initialization](turn-initialization.md), [deck](standard-deck.md), [i18n](i18n-plan.md).
