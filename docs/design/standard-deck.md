# Standard deck and Canvas deal

`StandardDeck.createCards()` returns a fresh mutable list of 42 cards. The default `GameSetup` adds four Favors, one Soundcheck and one Second Chance to that list. The supplied-deck constructor uses the caller’s inventory. Both constructors use `CardDistribution` for the same deal. [Canvas-linked publisher rules](https://cdn.shopify.com/s/files/1/0345/9180/1483/files/Exploding-Kittens_Grab-N-Game_Instructions_2023.pdf?v=1712786226)

| Copies | Card types |
| --- | --- |
| 3 each | Exploding Kitten, Attack, Skip |
| 5 | Defuse |
| 4 each | Shuffle, Nope, See the Future, Tacocat, Hairy Potato Cat, Beard Cat, Rainbow-Ralphing Cat |

The 48-card project deck yields draw piles of 34, 29 and 24 cards for two, three and four players respectively. The [current boundaries](../bva/CanvasSetup.md) cover both shuffles, spare Defuses and inventory conservation. The earlier Original Edition refactor is recorded below.

## Historical validation for PR #16

RED 68654a8: 9 cases ran, 6 failed (deck composition, independent mutable decks, and all four valid player counts); 3 existing validation cases already passed. GREEN c8e0efb: all 9 passed. After constructor refactoring, clean build qualityCheck passes all 98 tests, Checkstyle, SpotBugs, 131/131 lines, 46/46 branches, and 62/65 PIT mutants. The three survivors remain the two shuffle removals and the always-true Player.isAlive equivalent. No exclusions or thresholds changed.
