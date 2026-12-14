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

## Gameplay

`Game` coordinates each move and tracks its version so a pending action cannot be reused after another move. Its public methods and nested action types remain the entry points for callers.

| Class | Responsibility |
| --- | --- |
| `TurnOrder` | Track the active seat and owed turns, including stacked attacks and eliminated seats. |
| `DrawPile` | Handle drawing, Defuse reinsertion, previews, shuffling and moving the top card. |
| `HandTransfers` | Check opponents and card costs before transferring a Favor or Cat Pair card. |
| `NopeResponses` | Validate staged responses and project the donor's remaining hand before spending cards. |
| `WinCondition` | Identify a sole survivor or a player who has completed two Cat Pair steals. |

## Command-line interface

`Main` starts `ConsoleGame`, which coordinates turns, responses and card resolution. `ConsolePrompts` handles translated input, player handoffs and private displays.

Detailed designs: [setup](game-setup.md), [turn initialization](turn-initialization.md), [deck](standard-deck.md), [i18n](i18n-plan.md).
