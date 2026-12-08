# Integration testing plan

The table maps gameplay scenarios to automated tests. Austin reviewed two integration flows in [issue #29](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29), which is closed.

## Scope and approach
Run setup tests with the real classes so we check how they work together, including actual dealing. Use mocks or stubs for outside dependencies, such as input or storage, when needed.

| ID | Boundary/scenario | Expected result | Test/status |
| --- | --- | --- | --- |
| IT01 | Real setup with 2, 3 or 4 players | IDs/names/hands align, alive players, six cards each, N-1 kittens | GameSetupTest.initializesRealComponentsTogether; implemented |
| IT02 | Real standard deck, first/last starting index | All card frequencies conserved except removed surplus kittens; correct current player | StandardDeckTest.startsGameWithRealDeck; implemented |
| IT03 | Count 1/5/6, start -1/N, mismatched names, invalid supplied deck | Reject setup without publishing a usable game | GameSetupTest; StandardDeckTest; implemented |
| IT04 | Caller mutates names/deck/getter lists | Stored players/hands/order/pile unchanged | GameSetupTest.protectsStateAndUsesDefaultName; implemented |
| IT05 | Controller submits valid/invalid setup | Valid view shown; localized validation shown for invalid input | ConsoleGameTest and LanguageSelectionTest cover setup, default names, and retries in English and Spanish. |
| IT06 | Play/pass then ordinary draw | Hand/pile/current player updated once, card conservation maintained | GameTest and ConsoleGameTest cover ordinary draw, hand changes and turn advancement. |
| IT07 | Kitten with/without Defuse, reinsertion at start/end | Defuse consumed and kitten reinserted, or player eliminated | GameTest and ConsoleGameTest cover both outcomes and reinsertion boundaries. |
| IT08 | Attack/Skip and eliminated-player traversal | Correct outstanding turn count and next living player | [AttackTest](../../src/test/java/domain/AttackTest.java) covers stacked attacks, Skip consuming one owed turn, and elimination canceling the remaining turns. [ConsoleGameTest.attackRequiresTwoTurnsThroughConsole](../../src/test/java/ui/ConsoleGameTest.java) drives two draws through the CLI. [GameTest.skipsEliminatedPlayersAcrossRounds](../../src/test/java/domain/GameTest.java) verifies traversal. |
| IT09 | Final elimination | Exactly one winner; further game actions rejected | GameTest verifies action rejection. ConsoleGameTest verifies the winner message and that input consumption stops. |
| IT10 | English and Spanish with non-ASCII names | Same domain state, translated display, names preserved | LanguageSelectionTest runs a fixed deck to the same winner in both languages and checks private reveals. |
| IT11 | Second Cat Pair steal, English and Spanish | Winning steal transfers a card, clears the private reveal, announces the winner, and ends input | `CatPairWinTest` covers independent players and Nope responses. `LanguageSelectionTest.winningPairClearsPrivateRevealThenAnnouncesWinnerAndStops` checks both languages and the unread next command. |

## Execution and evidence
Run ./gradlew test --tests domain.GameSetupTest --tests domain.StandardDeckTest for setup integration. These tests intentionally run in the ordinary JUnit task so CI cannot omit them. Run ./gradlew clean build qualityCheck --continue --no-daemon for all checks. Reports: build/reports/tests/test, build/reports/jacoco/test, build/reports/pitest, build/reports/checkstyle, build/reports/spotbugs.

Run `./gradlew test --tests ui.ConsoleGameTest` for the console scenarios. At `9c07d6c` the initial eight cases compiled and failed on assertions. They passed with the implementation in `caf463f`. The November 24 run passed 125 tests after regression cases were added for mutation findings. A full game through `./gradlew -q run --console=plain` reached a winner after both players used Defuse. See [quality results](../quality-tools.md).

For future randomized gameplay, inject a controlled shuffle/random source at the relevant boundary and test invariants plus deterministic scenarios; avoid flaky assertions that a random deck must differ on every run. Record seed and operation sequence when a randomized test fails.

## Two feature checks from Week 9

| Flow | Automated evidence | What we checked |
| --- | --- | --- |
| Setup through the first playable turn | [GameSetupTest.initializesRealComponentsTogether](../../src/test/java/domain/GameSetupTest.java) and [ConsoleGameTest.startsTwoPlayerGameAfterBadCountsAndSeats](../../src/test/java/ui/ConsoleGameTest.java) | The domain test connects setup components at each supported count. The CLI rejects bad counts and seats, accepts corrected input, and announces the first player's turn. |
| Kitten draw, Defuse, and elimination | [ConsoleGameTest](../../src/test/java/ui/ConsoleGameTest.java), methods `defuseAcceptsEitherEndAfterRejectingInvalidPositions` and `skipThenKittenAnnouncesTheWinnerAndStopsReading` | Scripted console input drives the real game. The tests check both reinsertion boundaries, spending the Defuse, the surviving player, and that the CLI stops reading after the win. |

The four named methods ran as eight JUnit cases on the implementation from `aae5422`. All eight passed with zero skips. [Issue #29](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29) tracks teammate review and the CI evidence.

## Canvas 2–4 player verification

After PRs #41 and #42 merged, five named methods ran as eight passing cases with zero skips on `338a1d5`. The three `initializesRealComponentsTogether` cases covered two, three and four players. The console tests `startsTwoPlayerGameAfterBadCountsAndSeats` and `startsAtTheLastOfFourSeats` reached the first and last seats. Two reinsertion cases covered positions 0 and 1 of a one-card pile. The elimination case announced the surviving winner and stopped reading commands. [Merged-main CI](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/actions/runs/47445805492) · [Teammate review in #29](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/29)

## Review and completion
Before implementation: agree interfaces, document BVA, open draft PR, commit/run failing tests, implement minimal behavior, then run the suite. Each integration bug should yield a reproducing test and linked fix. Mark a feature done after its tests pass and a teammate reviews it. The [December 5 review](../weekly-report/report.md#final-review-december-5) records Austin's review of setup through the first turn and kitten draws through Defuse or elimination. These two flows provide evidence for the integration criterion on page 3 of the grading rubric.
