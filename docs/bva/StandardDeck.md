# StandardDeck BVA

createCards() has no input boundary; test output inventory and independence partitions. Private constructor is not public API.

| ID | Method | State/input | Expected | Implemented |
| --- | --- | --- | --- | --- |
| SD01 | createCards() | Fresh call | Exactly 42 cards and exact counts of all 11 types; no extra types | [containsExactGrabAndGameCards](../../src/test/java/domain/StandardDeckTest.java#L15) |
| SD02 | createCards() | Two calls; clear/mutate first list; call again | Mutable independent lists; other decks unchanged | [eachDeckIsIndependentAndMutable](../../src/test/java/domain/StandardDeckTest.java#L33) |
| SD03 | createCards() through GameSetup | 2–4 players | Sufficient inventory; conservation and N-1 kittens after setup | [startsGameWithRealDeck](../../src/test/java/domain/StandardDeckTest.java#L45) |
