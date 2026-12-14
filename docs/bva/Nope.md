# Nope boundary value analysis

## Inputs and boundaries

- **Original action**. Attack, Skip, Shuffle, See the Future, Favor, Second Chance, Soundcheck, or two matching cat cards. The actor must hold the required cards. Second Chance requires a nonempty draw pile. Favor and Cat Pair require a living opponent with at least one card at declaration. Draw, Exploding Kitten, Defuse, and a standalone Nope have no response window.
- **Responder seat**. Domain seats range from zero to player count minus one. The CLI displays seats starting at one. There are two to four seats, and only living players may respond. The actor is eligible.
- **Copies and chain length**. A response requires one available Nope from that seat. Repeated responses require one copy each. Zero responses allow the action. An odd count cancels it, and a positive even count allows it after all responses have been spent.
- **Game state**. Declarations and resolution require an active game with no pending kitten reinsertion. A declaration becomes stale after any game action changes the state.
- **CLI input**. The localized response is `nope` in English and `ni hablar` in Spanish. Enter passes. Invalid input keeps the prompt on the same seat. The window closes after every living seat passes in succession. Each accepted response resets the pass count.

## Expected outcomes and implementation coverage

| ID | Methods | Boundary or scenario | Expected outcome | Automated coverage |
| --- | --- | --- | --- | --- |
| N01 | `declareAction`, `validateResponses`, `isCanceledBy`, `resolve` | 0, 1, 2, or 3 responses, including the actor and a repeat responder | Resolve by parity. Spend the original card and one Nope per accepted response. | [resolvesByParityIncludingActorAndRepeatedResponses](../../src/test/java/domain/NopeTest.java#L26) |
| N02 | `validateResponses`, `resolve` | Missing or insufficient Nopes, null, negative or out-of-range seat, eliminated seat | Reject the full chain without spending any cards. | [invalidResponseChainsAreAtomicAndCanBeRetried](../../src/test/java/domain/NopeTest.java#L45), [eliminatedPlayerCannotRespondEvenWithNope](../../src/test/java/domain/NopeTest.java#L63) |
| N03 | `declareAction`, `declareFavor`, `declareCatPair`, `resolve` | Missing action card, empty pile for Second Chance, mismatched or insufficient cat cards, invalid target or Favor choice | Reject before spending any cards. The CLI offers no window for an invalid declaration. | [rejectsInvalidDeclarationsBeforeResponses](../../src/test/java/domain/NopeTest.java#L77), [invalidCommandsAndHandLeaveTheTurnAvailableForDraw](../../src/test/java/ui/ConsoleGameTest.java#L172) |
| N04 | `declareAction`, `resolve`, `getTurnsRemaining` | Cancel Attack or Skip while owing two turns | Preserve both the current player and debt. The next draw still counts toward the debt. | [cancellationPreservesAttackDebtAndCurrentPlayer](../../src/test/java/domain/NopeTest.java#L95) |
| N05 | `declareAction`, `resolve` | Cancel Shuffle, Second Chance, See the Future, or Soundcheck | Preserve the draw pile and suppress previews and kitten counts. | [cancellationLeavesThePileAndSuppressesReveals](../../src/test/java/domain/NopeTest.java#L108), [nopeWindowRejectsInvalidResponsesAndCancelsWithoutShowingFutureCards](../../src/test/java/ui/ConsoleGameTest.java#L462) |
| N06 | `declareFavor`, `declareCatPair`, `resolve` | Cancel Favor or a Cat Pair with three matching copies available | Transfer nothing. Spend Favor or exactly two matching cats. | [canceledFavorDoesNotTransfer](../../src/test/java/domain/NopeTest.java#L121), [canceledPairSpendsExactlyTwoMatchingCardsAndDoesNotSteal](../../src/test/java/domain/NopeTest.java#L131), [canceledFavorNeverShowsDonorChoices](../../src/test/java/ui/ConsoleGameTest.java#L597) |
| N07 | `favorChoices`, `resolve` | Allow Favor or Cat Pair after a target has spent some or all of their cards on responses | Transfer only a remaining card. If none remain, spend the original action without a transfer. | [favorSelectsFromRemainingCardsAfterTwoResponses](../../src/test/java/domain/NopeTest.java#L142), [catPairCanOnlyStealCardsLeftAfterResponses](../../src/test/java/domain/NopeTest.java#L163), [aTargetCanSpendTheirEntireHandOnResponses](../../src/test/java/domain/NopeTest.java#L153) |
| N08 | `draw`, `reinsertKitten`, `declareAction`, `resolve` | Draw, Exploding Kitten, Defuse, reinsertion, game over, stale declaration | No Nope window for the excluded actions. Block resolution during reinsertion, after game over, or after intervening state changes. | [drawKittenAndDefuseNeverOpenAResponseWindow](../../src/test/java/domain/NopeTest.java#L209), [declarationAndResolutionAreBlockedDuringReinsertionOrGameOver](../../src/test/java/domain/NopeTest.java#L228), [aNormalActionInvalidatesAnEarlierDeclaration](../../src/test/java/domain/NopeTest.java#L173) |
| N09 | `ConsoleGame.play` | EOF or input error before resolution, including before the donor completes Favor | Abandon the uncommitted declaration and staged responses. Preserve hands and turn state. | [endOfInputAbandonsTheUnresolvedChain](../../src/test/java/ui/ConsoleGameTest.java#L500), [inputExceptionAbandonsTheUnresolvedChain](../../src/test/java/ui/ConsoleGameTest.java#L511), [favorStopsOnEofAtThePrivateChoiceEvenAfterTwoNopes](../../src/test/java/ui/ConsoleGameTest.java#L522) |
| N10 | `ConsoleGame.play` | English prompts and retry, Spanish counter-response, four seats with an eliminated player | Localize prompts, card names, errors, and commands. Rotate through living seats in seat order. | [nopeWindowRejectsInvalidResponsesAndCancelsWithoutShowingFutureCards](../../src/test/java/ui/ConsoleGameTest.java#L462), [actorCanCounterNopeInSpanish](../../src/test/java/ui/ConsoleGameTest.java#L481), [fourSeatWindowSkipsEliminatedSeatsAndReachesLastSeat](../../src/test/java/ui/ConsoleGameTest.java#L609) |

## Regression cases for issue #33

- An old declaration stays stale after two intervening moves, including card play followed by a draw, drawing and reinserting a kitten, two transfers, and cancellation followed by a draw. Checking private Favor choices also validates the declaration. A donor may keep an unspent Nope as a selectable card.
- If a target spends their final card on a Nope and the actor counters it, the CLI reports the empty target for Favor and Cat Pair. Neither effect transfers a card. Favor returns the keyboard to the actor.
- A public response window clears the private display before announcing the action. An odd Nope chain ends resolution immediately. If input ends at the private handoff for See the Future, the card stays in hand and the pile stays hidden.

- Reject untargeted Favor and Cat Pair declarations, a null cat type, donor queries for canceled or unrelated actions, and invalid gift indices for empty or nonempty donor hands. An eliminated seat holding cards is still ineligible as a target.
- EOF before selecting a pair, target, or response preserves the hands. EOF after a successful steal hides the private identity while retaining the committed transfer. A canceled pair spends the two cats without transferring a card.

## Resolution

The CLI declares the original card and prompts every living seat without listing Nope ownership. It stages valid responses until the window closes. Favor's private card choice comes after the response window if the action survives. The donor sees the hand projected after spending the staged Nopes.

The domain revalidates the declaration, all response seat counts, and any required Favor card index before committing. It spends every Nope once. A canceled action spends its original card or cards and stops there. An allowed action uses the existing game methods when its effect is applicable.

## Repeated donor responses

If the donor and requester each play two Nopes, the two remaining donor cards keep their order. Index 2 must fail before either player spends a card. Retrying at index 1 transfers the last card. See [repeatedDonorResponsesPreserveTheProjectedFavorOrderOnRetry](../../src/test/java/domain/NopeTest.java#L240).
