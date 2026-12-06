# Elimination and winner detection

These cases begin with no Cat Pair winner. The [Cat Pair victory analysis](CatPairWin.md) covers the independent steal threshold. These are regression tests added after the implementation in PRs #18 and #19. They do not establish test-first history for those PRs.

| ID | Method(s) | Input/state | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| EW01 | `Player`, `isAlive` | Newly created player | Alive | [playersShouldStartAlive](../../src/test/java/domain/PlayerInitializerTest.java#L62) |
| EW02 | `eliminate`, `isAlive` | First elimination | Dead; identity and hand unchanged | [eliminationIsPermanentAndDoesNotChangeIdentityOrHand](../../src/test/java/domain/PlayerEliminationTest.java#L9) |
| EW03 | `eliminate`, `isAlive` | Repeated elimination | Still dead | [eliminationIsPermanentAndDoesNotChangeIdentityOrHand](../../src/test/java/domain/PlayerEliminationTest.java#L9) |
| EW04 | `WinCondition`, `isGameOver`, `getWinner` | 0, 1, 2, 5 survivors | Winner only when exactly one survives | [identifiesOnlyASingleSurvivor](../../src/test/java/domain/WinConditionTest.java#L13) |
| EW05 | `getWinner` | Survivor at first or last list position | Correct player returned | [identifiesOnlyASingleSurvivor](../../src/test/java/domain/WinConditionTest.java#L13), [observesEliminationAfterConstructionAndFindsLastPlayer](../../src/test/java/domain/WinConditionTest.java#L31) |
| EW06 | `isGameOver`, `getWinner` | Elimination after constructing WinCondition | Updated state observed | [observesEliminationAfterConstructionAndFindsLastPlayer](../../src/test/java/domain/WinConditionTest.java#L31) |
| EW07 | `WinCondition`, `getWinner` | Caller clears original player list | Membership retained by WinCondition | [observesEliminationAfterConstructionAndFindsLastPlayer](../../src/test/java/domain/WinConditionTest.java#L31) |
| EW08 | `WinCondition`, `isGameOver`, `getWinner` | Empty player list | No winner; not a valid playable game | [emptyListHasNoWinner](../../src/test/java/domain/WinConditionTest.java#L44) |

Player references remain shared intentionally so WinCondition sees eliminations. Collection membership is copied. GameSetup also returns shared Player objects; it does not promise immutable player state.
