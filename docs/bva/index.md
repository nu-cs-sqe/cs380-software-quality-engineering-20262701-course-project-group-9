# Boundary value analysis

Each class page identifies the method, starting state, expected result and corresponding JUnit assertion. Parameterized tests check each input listed in their row. The [course template](README.md) defines the required fields.

| Domain class | Analysis |
| --- | --- |
| `CardDistribution` | [CardDistribution cases](CardDistribution.md) |
| `DeckSetup` | [DeckSetup cases](DeckSetup.md) |
| `DrawPile` | [Draw and reinsertion](Game.md), [preview and shuffle](FutureAndShuffle.md), [Soundcheck](Soundcheck.md), [Second Chance](SecondChance.md) |
| `Game` | [Game cases](Game.md) |
| `Game.ActionResult` | [ActionResult cases](ActionResult.md) |
| `Game.PendingAction` | [PendingAction cases](PendingAction.md) |
| `GameActionException` | [GameActionException cases](GameActionException.md) |
| `GameSetup` | [GameSetup cases](GameSetup.md) |
| `HandTransfers` | [Favor](Favor.md) and [Cat Pair](CatPair.md) |
| `NopeResponses` | [Staged responses and donor hands](Nope.md) |
| `Player` | [Player cases](Player.md) |
| `PlayerInitializer` | [PlayerInitializer cases](PlayerInitializer.md) |
| `PlayerNames` | [PlayerNames cases](PlayerNames.md) |
| `PlayerSetup` | [PlayerSetup cases](PlayerSetup.md) |
| `StandardDeck` | [StandardDeck cases](StandardDeck.md) |
| `TurnInitialization` | [TurnInitialization cases](TurnInitialization.md) |
| `TurnOrder` | [Turn advancement](Game.md) and [Attack debt](Attack.md) |
| `WinCondition` | [WinCondition cases](WinCondition.md) |

## Feature and integration cases

- [Canvas deal for 2–4 players](CanvasSetup.md)
- [Attack and turn debt](Attack.md)
- [See the Future and Shuffle](FutureAndShuffle.md)
- [Favor transfers and private choices](Favor.md)
- [Second Chance](SecondChance.md)
- [Soundcheck](Soundcheck.md)
- [Matching cat pairs and random steals](CatPair.md)
- [Two successful steals](CatPairWin.md)
- [Nope responses and cancellation](Nope.md)
- [Elimination and last survivor](EliminationAndWinner.md)
- [ConsoleGame and ConsolePrompts setup, drawing, Skip and Defuse](ConsoleGame.md)
- [English and Spanish menus, commands and private reveals](LanguageSelection.md)

The case links describe the current test suite. The [weekly report](../weekly-report/report.md) records when analyses, tests and implementations were committed.
