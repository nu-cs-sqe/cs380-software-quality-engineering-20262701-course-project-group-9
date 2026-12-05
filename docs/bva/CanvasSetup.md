# Canvas setup boundaries (issue #30)

Isaiah selected the Canvas Grab & Game setup for 2–4 players. The [publisher’s rule sheet](https://cdn.shopify.com/s/files/1/0345/9180/1483/files/Exploding-Kittens_Grab-N-Game_Instructions_2023.pdf?v=1712786226) specifies a 42-card inventory. The project adds four Favors, one Soundcheck and one Second Chance before dealing.

| ID | Method(s) | Players | Starting hands | Spare Defuses available during the deal | Kittens in pile | Draw pile after deal | Implemented in JUnit |
| --- | --- | --- | --- | --- | --- | --- | --- |
| CS01 | `PlayerSetup`, `ConsoleGame.start` | 1 or 5 | Reject count or repeat the console prompt | — | — | — | [invalidPlayerCountShouldBeRejected](../../src/test/java/domain/CardDistributionTest.java#L85), [startsTwoPlayerGameAfterBadCountsAndSeats](../../src/test/java/ui/ConsoleGameTest.java#L214) |
| CS02 | `GameSetup`, `getPlayers`, `getDrawPile` | 2 | 2 hands of 6 | 3 | 1 | 34 | [startsGameWithRealDeck](../../src/test/java/domain/StandardDeckTest.java#L45), [spareDefusesCanFillTheLastSlotsInTheDeal](../../src/test/java/domain/CardDistributionTest.java#L68) |
| CS03 | `GameSetup`, `getPlayers`, `getDrawPile` | 3 | 3 hands of 6 | 2 | 2 | 29 | [startsGameWithRealDeck](../../src/test/java/domain/StandardDeckTest.java#L45), [spareDefusesCanFillTheLastSlotsInTheDeal](../../src/test/java/domain/CardDistributionTest.java#L68) |
| CS04 | `GameSetup`, `getPlayers`, `getDrawPile` | 4 | 4 hands of 6 | 1 | 3 | 24 | [startsGameWithRealDeck](../../src/test/java/domain/StandardDeckTest.java#L45), [spareDefusesCanFillTheLastSlotsInTheDeal](../../src/test/java/domain/CardDistributionTest.java#L68) |

Each player receives a guaranteed Defuse and five shuffled non-kitten cards. All spare Defuses enter the shuffle before the five-card deal. Count cards across all hands and the pile to verify that only unused kittens leave play. Verify the first and last starting seats in English and Spanish.

For two players, a supplied deck with three Defuses, nine ordinary cards and one kitten forces the spare Defuse into a hand. Eight ordinary cards leave the deal one short. Use fixed random seeds on distinct ordinary cards to verify the pre-deal shuffle and the final shuffle separately. The default base inventory is three kittens, five Defuses, three Attacks, three Skips, four Shuffles, four Nopes, four See the Futures and four of each of the four illustrated cat types (Tacocat, Hairy Potato Cat, Beard Cat and Rainbow-Ralphing Cat).
