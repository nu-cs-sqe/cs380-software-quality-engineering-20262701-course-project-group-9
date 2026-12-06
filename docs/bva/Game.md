# Game

Game owns its player and draw-pile state. Its public methods drive the console and can also be exercised with a fixed deck.

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| G01 | `Game(GameSetup)`, `getCurrentPlayer`, `getPlayers`, `getDrawPileSize`, `getWinner` | Two-player setup, last seat first. Eliminate players obtained from setup or from both game getters. | Internal players remain alive. The hand has six cards and the pile size matches setup. | [connectsSetupAndProtectsOwnedPlayers](../../src/test/java/domain/GameTest.java#L108) |
| G02 | `Game(players,deck,start)` | The starting lineup includes an eliminated player. | Reject the invalid lineup. | [rejectsAnEliminatedPlayerInTheStartingLineup](../../src/test/java/domain/GameTest.java#L100) |
| G03 | `draw`, `getCurrentPlayer`, `getDrawPileSize`, `getPlayers` | Last of two seats draws from a nonempty pile. | The top card enters the hand, the pile shrinks by one, and play wraps to the first seat. | [ordinaryDrawAddsCardAndWrapsTurn](../../src/test/java/domain/GameTest.java#L15) |
| G04 | `draw`, `getWinner` | Draw an undefused kitten with two or three players alive. | Eliminate the actor. Stop at one survivor or skip the eliminated seat on subsequent rounds. | [kittenEliminatesAndStopsAtWinner](../../src/test/java/domain/GameTest.java#L26), [skipsEliminatedPlayersAcrossRounds](../../src/test/java/domain/GameTest.java#L69) |
| G05 | `draw`, `skip`, `needsReinsertion`, `reinsertKitten` | An actor holding Defuse draws a kitten. Try to draw or Skip, then insert at −1, 0, pile size or size + 1. | Block other moves and reject out-of-range positions. Either endpoint consumes Defuse and advances the turn. | [defuseReinsertsAtBothEnds](../../src/test/java/domain/GameTest.java#L38), [cannotSpendSkipWhileHoldingAKittenForReinsertion](../../src/test/java/domain/GameTest.java#L90) |
| G06 | `skip` | Actor has two Skips. The next player has none. | Spend exactly one and advance without drawing. Reject the second player’s attempt without advancing. | [skipConsumesOneCardWithoutDrawing](../../src/test/java/domain/GameTest.java#L58) |
| G07 | `draw`, `reinsertKitten` | The draw pile is empty and there is no pending kitten. | Reject both operations and preserve the active seat. | [rejectsEmptyDrawAndUnexpectedReinsertion](../../src/test/java/domain/GameTest.java#L82) |

## Other public game operations

| Methods | Boundary cases |
| --- | --- |
| `attack`, `getTurnsRemaining` | [Attack](Attack.md) |
| `seeTheFuture`, `shuffle` | [FutureAndShuffle](FutureAndShuffle.md) |
| `secondChance` | [SecondChance](SecondChance.md) |
| `soundcheck` | [Soundcheck](Soundcheck.md) |
| `favor`, `favorTargets` | [Favor](Favor.md) |
| `catPair`, `availableCatPairs`, `catPairTargets` | [CatPair](CatPair.md) |
| `declareAction`, `declareFavor`, `declareCatPair` | [Nope](Nope.md) |
| `wonByCatPair` | [CatPairWin](CatPairWin.md) |

See [PendingAction](PendingAction.md) for both `resolve` overloads and [ActionResult](ActionResult.md) for public result accessors.
