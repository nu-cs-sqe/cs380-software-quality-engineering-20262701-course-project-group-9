# GameSetup BVA

The four getters are `getPlayers`, `getDrawPile`, `getTurnOrder` and `getCurrentPlayerIndex`.

| ID | Public methods | State/input | Expected | Implemented |
| --- | --- | --- | --- | --- |
| GS01 | supplied-deck constructor, all getters | Counts 2,3,4; valid names/deck; last starting index | Ordered players/IDs, six-card hands, N-1 kittens, correct order/current index | [initializesRealComponentsTogether](../../src/test/java/domain/GameSetupTest.java#L26) |
| GS02 | supplied-deck constructor | Counts 1,5,6 | IllegalArgumentException | [rejectsInvalidCounts](../../src/test/java/domain/GameSetupTest.java#L57) |
| GS03 | supplied-deck constructor | Count 2, start -1 or 2 | IllegalArgumentException | [rejectsInvalidStart](../../src/test/java/domain/GameSetupTest.java#L63) |
| GS04 | supplied-deck constructor | Count 2, one name | IllegalArgumentException | [rejectsMismatchedNames](../../src/test/java/domain/GameSetupTest.java#L68) |
| GS05 | supplied-deck constructor | Null, empty, insufficient deck | IllegalArgumentException | [rejectsNullEmptyAndInsufficientDecks](../../src/test/java/domain/GameSetupTest.java#L73) |
| GS06 | all getters, supplied-deck constructor | Clear source names/deck and returned player/hand/pile/order lists; blank/trimmed names; start 0 | Internal state unchanged; defaults/trim applied; start 0 | [protectsStateAndUsesDefaultName](../../src/test/java/domain/GameSetupTest.java#L80) |
| GS07 | standard-deck constructor, all getters | Counts 2,3,4; start 0 and N-1 | Six-card hands, correct current index, exact card conservation under chosen policy | [startsGameWithRealDeck](../../src/test/java/domain/StandardDeckTest.java#L45) |
| GS08 | standard-deck constructor | Counts 1/5/6, start -1/N, name mismatch | IllegalArgumentException | [rejectsInvalidCount](../../src/test/java/domain/StandardDeckTest.java#L78), [rejectsInvalidStartAndNames](../../src/test/java/domain/StandardDeckTest.java#L84) |

The [integration plan](../testing/integration-plan.md) follows setup into the first turn.
