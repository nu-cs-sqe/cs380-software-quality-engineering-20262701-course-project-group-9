# WinCondition

The constructor copies the list of seats. It observes later eliminations on the players in those seats. The five-player fixture tests survivor counting independently of the 2–4 player setup rule.

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| WC01 | `WinCondition`, `isGameOver`, `getWinner` | Empty list, or zero, one, two or five survivors. | Only one survivor ends the game and is returned as winner. Every other count returns an empty winner. | [emptyListHasNoWinner](../../src/test/java/domain/WinConditionTest.java#L44), [identifiesOnlyASingleSurvivor](../../src/test/java/domain/WinConditionTest.java#L13) |
| WC02 | `WinCondition`, `isGameOver`, `getWinner` | Clear the original list after construction, then eliminate the first of two players. | Play continues before elimination. The final seat wins afterward. | [observesEliminationAfterConstructionAndFindsLastPlayer](../../src/test/java/domain/WinConditionTest.java#L31) |
| WC03 | `getWinner` | A living player completes two Cat Pair steals while their opponent is still alive. | The actor wins on the second transfer. | [samePlayerMayWinOnOneTurnAndNoFurtherActionIsAllowed](../../src/test/java/domain/CatPairWinTest.java#L17) |

[Cat Pair victory boundaries](CatPairWin.md) cover cancellation, separate players, replay and new games.
