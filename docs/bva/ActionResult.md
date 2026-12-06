# Game.ActionResult

The result describes a committed declaration. The console consumes these values when it displays a reveal or announces the public outcome.

| ID | Method(s) under test | State or input | Expected result | Implemented in JUnit |
| --- | --- | --- | --- | --- |
| AR01 | `isCanceled` | Attack with zero through three Nope responses. | Odd counts cancel. Even counts allow the effect. | [resolvesByParityIncludingActorAndRepeatedResponses](../../src/test/java/domain/NopeTest.java#L26) |
| AR02 | `getFutureCards`, `getKittenCount` | One Nope cancels a preview or count. | The preview is empty and the count is zero. The pile is preserved. | [cancellationLeavesThePileAndSuppressesReveals](../../src/test/java/domain/NopeTest.java#L108) |
| AR03 | `getFutureCards`, `getKittenCount` | Future or Soundcheck resolves normally. | The console shows the private preview or announces the public count. | [seeTheFutureClearsScreenAfterEnter](../../src/test/java/ui/ConsoleGameTest.java#L36), [soundcheckAnnouncesOnlyTheCountAndLetsTheSamePlayerDraw](../../src/test/java/ui/ConsoleGameTest.java#L130) |
| AR04 | `getStolenCard` | A Cat Pair is canceled, or the target has a gift left after an even response chain. | The result contains no card for cancellation and the transferred gift for the successful steal. | [canceledPairSpendsExactlyTwoMatchingCardsAndDoesNotSteal](../../src/test/java/domain/NopeTest.java#L131), [catPairCanOnlyStealCardsLeftAfterResponses](../../src/test/java/domain/NopeTest.java#L163) |
