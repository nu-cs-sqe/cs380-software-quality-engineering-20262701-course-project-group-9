# Game setup requirements

As a player, I want setup to create the players, deal their hands and start the first turn. The English and Spanish consoles use the same rules. [Canvas rules and project additions](game-rules.md)

| ID | Requirement | Evidence |
| --- | --- | --- |
| S01 | Support 2–4 players. Prompt again for an invalid count. | PlayerSetupTest, ConsoleGameTest, LanguageSelectionTest |
| S02 | Preserve seat order, trim names, supply blank-name defaults, and assign IDs from 0 to N−1. | PlayerInitializerTest, GameSetupTest |
| S03 | Every player starts alive with one guaranteed Defuse and five more cards. Spare Defuses are eligible to be dealt. Starting hands contain zero kittens. | CardDistributionTest, GameSetupTest |
| S04 | Add N−1 kittens after the deal. Preserve all other cards across hands and pile. | StandardDeckTest.startsGameWithRealDeck |
| S05 | Shuffle the non-kitten pool after reserving the guaranteed Defuses. Shuffle the draw pile again after adding the kittens. | CardDistributionTest shuffle cases |
| S06 | Accept starting indices 0 through N−1 and begin cyclic turn order at the selected seat. | TurnInitializationTest |
| S07 | Protect setup state against changes to input and returned lists. | GameSetupTest, CardDistributionTest |
| S08 | Start default games from the 42-card Canvas base plus four Favors, one Soundcheck and one Second Chance. The supplied-deck constructor takes its inventory from the caller. | StandardDeckTest, GameSetupTest |

## Starting a game

1. Choose a language, player count, names and first seat. The console repeats an invalid count or seat prompt in the selected language.
2. Validate the setup and reserve one Defuse per player. Deal five cards to each player from the shuffled pool, including any spare Defuses.
3. Add the required kittens to the remaining pile, shuffle and start the selected player’s turn.

The domain API rejects mismatched name counts, invalid seat indices, insufficient cards and null or blank card entries. See the [boundary cases](../bva/CanvasSetup.md).
