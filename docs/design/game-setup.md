# Game setup integration

GameSetup initializes two to four players, aligns their six-card hands with the seat order and starts at the selected seat. It uses PlayerInitializer, DeckSetup, CardDistribution and TurnInitialization. The default constructor builds the project deck and the supplied-deck constructor copies the caller’s inventory. See the [setup requirements](../requirements/game-setup.md), [boundary cases](../bva/CanvasSetup.md) and [integration tests](../testing/integration-plan.md).

## Historical validation for PR #15
Actual red commit 1f4ba10: all 12 new integration cases failed against stubs. Green run: 83 tests pass; Checkstyle and SpotBugs pass; JaCoCo 121/121 lines and 52/52 branches; PIT 59/62 killed. Two surviving mutations remove existing shuffles; the third replaces Player.isAlive with true, equivalent while Player has no elimination behavior. No exclusions added. Player and PlayerInitializer are final to satisfy constructor safety checks. This original run used supplied decks; subsequent StandardDeckTest covers automatic decks. The application is not yet playable.
