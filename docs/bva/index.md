# BVA index

[Canvas setup boundaries](CanvasSetup.md) cover the 2–4 player deal, six-card hands, spare Defuses and final draw-pile sizes.

| Non-view class | Analysis |
| --- | --- |
| PlayerSetup | [Player count](../player-setup-bva.md) |
| PlayerNames | [Names](../player-names-bva.md) |
| PlayerInitializer | [Initializer](PlayerInitializer.md) |
| Player | [Player](Player.md) |
| DeckSetup | [Deck validation](../deck-setup-bva.md) |
| CardDistribution | [Dealing](CardDistribution.md) |
| TurnInitialization | [Turns](TurnInitialization.md) |
| GameSetup | [Coordinator](GameSetup.md) |
| StandardDeck | [Inventory](StandardDeck.md) |

The general documentation requirements remain in [README](README.md). Implemented means the corresponding assertion exists, not that original development history has been reconstructed. Planned gameplay tests are listed in their plans.

- [Elimination and winner regression coverage](EliminationAndWinner.md)
- [Two successful Cat Pair steals](CatPairWin.md)
- [Drawing, Skip and Defuse](Game.md)
- [Favor transfers and shared-keyboard choices](Favor.md)
- [Soundcheck counts, turn behavior, and setup](Soundcheck.md)
- [Command-line setup and turn inputs](ConsoleGame.md)
- [English and Spanish selection, commands, and private reveals](LanguageSelection.md)
