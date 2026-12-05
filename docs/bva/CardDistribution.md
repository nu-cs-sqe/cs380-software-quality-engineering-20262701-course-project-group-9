# Card Distribution – Boundary Value Analysis

## Feature Description

The Card Distribution feature performs the initial Exploding Kittens deal from a supplied deck.

Each player receives one Defuse card and five shuffled non-kitten cards, which can include spare Defuses. The draw pile contains the remaining cards and exactly one fewer Exploding Kitten than the number of players.

## Input Partitions

- Valid player counts from 2 through 4
- Player counts below 2 or above 4
- Decks with enough or too few Defuse cards
- Decks with enough or too few Exploding Kittens
- Decks with enough or too few other cards
- Null decks and decks containing null or blank cards

## Test Case Design

### Method under test: `CardDistribution(int playerCount, List<String> deck)`

| Test Case | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| CD01 | 2 players and sufficient cards | Each player receives a guaranteed Defuse and five more cards | [initialDealShouldGiveEachPlayerOneGuaranteedDefuseAndFiveMoreCards](../../src/test/java/domain/CardDistributionTest.java#L12) |
| CD02 | 3 players and sufficient cards | Each player receives a guaranteed Defuse and five more cards | [initialDealShouldGiveEachPlayerOneGuaranteedDefuseAndFiveMoreCards](../../src/test/java/domain/CardDistributionTest.java#L12) |
| CD03 | 4 players and sufficient cards | Each player receives a guaranteed Defuse and five more cards | [initialDealShouldGiveEachPlayerOneGuaranteedDefuseAndFiveMoreCards](../../src/test/java/domain/CardDistributionTest.java#L12) |
| CD04 | 1 player | IllegalArgumentException | [invalidPlayerCountShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L85) |
| CD05 | 5 players | IllegalArgumentException | [invalidPlayerCountShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L85) |
| CD06 | Fewer than one Defuse per player | IllegalArgumentException | [deckWithoutEnoughDefuseCardsShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L99) |
| CD07 | Fewer than player count minus one Exploding Kittens | IllegalArgumentException | [deckWithoutEnoughExplodingKittensShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L108) |
| CD08 | Fewer than five additional cards per player after reserving Defuses | IllegalArgumentException | [deckWithoutEnoughOtherCardsShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L117) |
| CD09 | Null deck | IllegalArgumentException | [nullDeckShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L126) |
| CD10 | Deck containing a null or blank card | IllegalArgumentException | [nullCardShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L141), [blankCardShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L132) |

### Method under test: `getHands()`

| Test Case | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| CD11 | Distribution completed for 2 players | Hands are returned in player order with 6 cards each; changes to returned lists do not affect stored hands | [gettersShouldReturnCopies](../../src/test/java/domain/CardDistributionTest.java#L150) |

### Method under test: `getDrawPile()`

| Test Case | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| CD12 | Distribution completed for 2 players | Draw pile contains exactly 1 Exploding Kitten and remaining cards; changes to returned list do not affect the stored draw pile | [extraExplodingKittensShouldNotBeAddedToDrawPile](../../src/test/java/domain/CardDistributionTest.java#L45), [gettersShouldReturnCopies](../../src/test/java/domain/CardDistributionTest.java#L150) |
| CD13 | Distribution completed for 4 players | Draw pile contains exactly 3 Exploding Kittens | [drawPileShouldContainPlayerCountMinusOneExplodingKittens](../../src/test/java/domain/CardDistributionTest.java#L32) |
| CD14 | Supplied deck contains more Exploding Kittens than needed | Draw pile still contains exactly player count minus one Exploding Kittens | [extraExplodingKittensShouldNotBeAddedToDrawPile](../../src/test/java/domain/CardDistributionTest.java#L45) |

## Testing Approach

The JUnit 5 tests check card counts and distribution constraints. CD15 and CD16 also check outcomes with fixed seeds.

## Shuffle regression cases for issue #33

Both fixtures exercise the seeded `CardDistribution` constructor and `getDrawPile()` with two players. A fixed random seed makes the expected outcome repeatable. The regular game chooses its own random values.

| Case | Initial deck and observation | Expected result | Implemented in JUnit |
| --- | --- | --- | --- |
| CD15, before the deal | Two Defuses, one kitten, and 11 ordinary cards labeled Card 0 through Card 10. Deal with seed 0. Inspect the leftover ordinary card independently of its position. | Card 0 remains in the draw pile. Dealing in input order would leave Card 10. | [shufflesOrdinaryCardsBeforeDealing](../../src/test/java/domain/CardDistributionTest.java#L166) |
| CD16, after the deal | Two Defuses, one kitten and 11 ordinary cards. The two-card pile is assembled with the remaining ordinary card before the kitten. Deal with seed 4099. | The final pile is the kitten followed by the ordinary card. This seed also swaps the two cards when the earlier shuffle is omitted, isolating the final shuffle. | [shufflesTheAssembledDrawPile](../../src/test/java/domain/CardDistributionTest.java#L177) |
