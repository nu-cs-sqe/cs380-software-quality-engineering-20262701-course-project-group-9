
# See the Future and Shuffle – Test Case Design

## Feature Description

See the Future allows the current player to view up to three cards
from the top of the draw pile without changing their order.

Shuffle randomly rearranges the remaining draw pile.

Both actions consume their corresponding card and keep the
current player's turn active.

## BVA Step 4: Test Case Design

- FS15: `shuffle(Random)` with a null random source rejects the action before spending Shuffle or changing the turn or pile. Implemented in [nullShuffleSourcePreservesCardAndPileOrder](../../src/test/java/domain/FutureAndShuffleTest.java#L26).

### See the Future

- FS01: Empty Draw Pile
  - Methods: `seeTheFuture`
  - Test: [seeFutureWithEmptyDeck](../../src/test/java/domain/FutureAndShuffleTest.java#L35)
  - input: deck = [], hand = ["See the Future"]
  - output: Returned cards = []

- FS02: One Card in Draw Pile
  - Methods: `seeTheFuture`
  - Test: [seeFutureWithOneCard](../../src/test/java/domain/FutureAndShuffleTest.java#L43)
  - input: deck = ["Skip"], hand = ["See the Future"]
  - output: Returned cards = ["Skip"]

- FS03: Two Cards in Draw Pile
  - Methods: `seeTheFuture`
  - Test: [seeFutureWithTwoCards](../../src/test/java/domain/FutureAndShuffleTest.java#L53)
  - input: deck = ["Skip", "Attack"], hand = ["See the Future"]
  - output: Returned cards = ["Skip", "Attack"]

- FS04: Exactly Three Cards
  - Methods: `seeTheFuture`
  - Test: [seeFutureWithThreeCards](../../src/test/java/domain/FutureAndShuffleTest.java#L66)
  - input: deck = ["Skip", "Attack", "Favor"]
  - output: Returned cards = ["Skip", "Attack", "Favor"]

- FS05: More Than Three Cards
  - Methods: `seeTheFuture`
  - Test: [seeFutureWithFourCardsOnlyShowsThree](../../src/test/java/domain/FutureAndShuffleTest.java#L79)
  - input: deck = ["Skip", "Attack", "Favor", "Nope"]
  - output: Returned cards = ["Skip", "Attack", "Favor"]

- FS06: Missing See the Future Card
  - Methods: `seeTheFuture`
  - Test: [seeFutureRequiresCard](../../src/test/java/domain/FutureAndShuffleTest.java#L95)
  - input: hand = ["Skip"]
  - output: IllegalStateException

### Shuffle

- FS07: Empty Draw Pile
  - Methods: `shuffle`
  - Test: [shuffleWithEmptyDeck](../../src/test/java/domain/FutureAndShuffleTest.java#L122)
  - input: deck = [], hand = ["Shuffle"]
  - output: Empty draw pile

- FS08: One Card
  - Methods: `shuffle`
  - Test: [shuffleWithOneCard](../../src/test/java/domain/FutureAndShuffleTest.java#L131)
  - input: deck = ["Skip"], hand = ["Shuffle"]
  - output: Draw pile contains ["Skip"]

- FS09: Multiple Cards
  - Methods: `shuffle`
  - Test: [shuffleChangesDrawOrderWithFixedSeed](../../src/test/java/domain/FutureAndShuffleTest.java#L145)
  - input: deck = ["Skip", "Attack", "Favor", "Nope"]
  - output: Same cards and quantities after shuffling

- FS10: Missing Shuffle Card
  - Methods: `shuffle`
  - Test: [shuffleRequiresCard](../../src/test/java/domain/FutureAndShuffleTest.java#L180)
  - input: hand = ["Skip"]
  - output: IllegalStateException

## Additional Functional Tests

- FS11: See the Future Does Not End Turn
  - Methods: `seeTheFuture`
  - Test: [seeFutureConsumesCardWithoutEndingTurn](../../src/test/java/domain/FutureAndShuffleTest.java#L108)
  - input: Current player uses See the Future
  - output: Current player remains unchanged

- FS12: Shuffle Does Not End Turn
  - Methods: `shuffle`
  - Test: [shuffleConsumesCardWithoutEndingTurn](../../src/test/java/domain/FutureAndShuffleTest.java#L193)
  - input: Current player uses Shuffle
  - output: Current player remains unchanged

- FS13: Played Cards Are Consumed
  - Methods: `seeTheFuture`, `shuffle`
  - Test: [seeFutureConsumesCardWithoutEndingTurn](../../src/test/java/domain/FutureAndShuffleTest.java#L108), [shuffleConsumesCardWithoutEndingTurn](../../src/test/java/domain/FutureAndShuffleTest.java#L193)
  - input: Hand contains one action card
  - output: Played card is removed from the hand

- FS14: Reinsertion Prevents Card Actions
  - Methods: `seeTheFuture`, `shuffle`
  - Test: [actionsBlockedDuringReinsertion](../../src/test/java/domain/FutureAndShuffleTest.java#L208)
  - input: Player is resolving an Exploding Kitten
  - output: IllegalStateException

## Testing Approach

Use JUnit 5 and follow Red-Green-Refactor.

Commit failing tests separately before implementing production code.
