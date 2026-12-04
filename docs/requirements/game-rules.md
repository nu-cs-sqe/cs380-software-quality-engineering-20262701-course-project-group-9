# Game rules and setup

Isaiah selected the 2023 Grab & Game setup linked by Canvas on December 4. The project uses the publisher’s 42-card base for two to four players and adds four Favors, one Soundcheck and one Second Chance. [Canvas project resources](https://canvas.northwestern.edu/courses/258102/pages/project-resources) · [Publisher’s setup steps 1–6](https://cdn.shopify.com/s/files/1/0345/9180/1483/files/Exploding-Kittens_Grab-N-Game_Instructions_2023.pdf?v=1712786226) · [Issue #30](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/30)

| Players | Cards per hand | Spare Defuses available before dealing | Kittens added after dealing | Draw pile |
| --- | --- | --- | --- | --- |
| 2 | 6 | 3 | 1 | 34 |
| 3 | 6 | 2 | 2 | 29 |
| 4 | 6 | 1 | 3 | 24 |

Set aside all kittens and give each player a Defuse. Shuffle the spare Defuses with the other non-kitten cards and deal five more cards per player. A starting hand can contain more than one Defuse. Return one fewer kitten than the number of players to the remaining pile and shuffle it. See the [deck inventory](../design/standard-deck.md) and [test boundaries](../bva/CanvasSetup.md).

## Current gameplay

A player wins by being the sole survivor or by completing two successful Cat Pair steals in one game. Each player accumulates steals independently across turns. An invalid or canceled pair earns no credit, and the target must have a card left when the pair resolves. Cat Pair transfers a card without eliminating its target, so the two win conditions cannot tie on a single move. See the [team decision](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-9/issues/27) and [boundary cases](../bva/CatPairWin.md).
