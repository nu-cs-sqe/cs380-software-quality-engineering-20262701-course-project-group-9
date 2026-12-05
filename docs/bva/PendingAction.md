# Game.PendingAction

A declaration allows players to respond before a card takes effect. The [Nope analysis](Nope.md) describes the individual action and command boundaries.

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| PA01 | `getCard` | The console opens a response window for See the Future. | The prompt identifies the declared action while the draw pile stays private. | [nopeWindowRejectsInvalidResponsesAndCancelsWithoutShowingFutureCards](../../src/test/java/ui/ConsoleGameTest.java#L462) |
| PA02 | `validateResponses`, `isCanceledBy`, `resolve` | Zero through three responses, including the actor and a repeated responder. | Validation preserves both hands. At resolution, odd counts cancel and each accepted Nope is spent once. | [resolvesByParityIncludingActorAndRepeatedResponses](../../src/test/java/domain/NopeTest.java#L26) |
| PA03 | `resolve` | Insufficient Nopes or an invalid responder, followed by a valid retry and a replay. | The invalid chain leaves the hands intact. The valid retry succeeds once. A replay is stale. | [invalidResponseChainsAreAtomicAndCanBeRetried](../../src/test/java/domain/NopeTest.java#L45) |
| PA04 | `favorChoices`, `resolve` | A donor spends a Nope and still has two gifts. Resolve with the second gift index. | Choices exclude the spent Nope. The actor gets the selected gift. | [favorSelectsFromRemainingCardsAfterTwoResponses](../../src/test/java/domain/NopeTest.java#L142) |
| PA05 | `favorChoices`, `resolve` | A donor spends their entire hand. | Choices are empty. An index is invalid. Resolution without a gift succeeds. | [aTargetCanSpendTheirEntireHandOnResponses](../../src/test/java/domain/NopeTest.java#L153) |
| PA06 | `favorChoices` | A resolved or superseded Favor declaration is queried after two transfers. | The stale declaration cannot reveal the donor’s hand. | [oldFavorCannotShowTheDonorsHandAfterTwoTransfers](../../src/test/java/domain/NopeTest.java#L198) |
