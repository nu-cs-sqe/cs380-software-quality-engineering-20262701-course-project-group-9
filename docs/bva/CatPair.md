# Cat Pair – Boundary Value Analysis

## 1. Feature Description

Cat Pair allows a player to play two identical cat cards
to steal one random card from another living player.

The stolen card is added to the current player's hand.

Playing Cat Pair does not draw a card or end the turn.

## 2. Supported Card Types

- Tacocat
- Cattermelon
- Hairy Potato Cat
- Beard Cat
- Rainbow-Ralphing Cat

Only identical cards from this list form a valid pair.

## 3. Input Parameters

- Number of matching cat cards in the current hand.
- Selected cat card type.
- Target player seat.
- Number of cards in the target player's hand.
- Current game state.
- Random card index.

## 4. Boundary Identification

### Matching Card Count

- 0 copies: Invalid.
- 1 copy: Invalid.
- 2 copies: Valid.
- 3 copies: Valid; consume exactly two.

### Target Hand Size

- 0 cards: Invalid.
- 1 card: Valid.
- 2 or more cards: Valid; steal one random card.

### Target Seat

- Negative seat: Invalid.
- Own seat: Invalid.
- Valid living opponent: Accepted.
- Out-of-range seat: Invalid.

### Game State

- Active game: Valid if all preconditions are satisfied.
- Pending kitten reinsertion: Invalid.
- Finished game: Invalid.

## 5. BVA Step 4: Test Cases

- CP01: Zero Matching Cards
  - Methods: `availableCatPairs`, `catPair`
  - Test: [noCatCardsIsRejected](../../src/test/java/domain/CatPairTest.java#L72)
  - input: hand = ["Skip"], cat = "Tacocat"
  - output: Reject; hand remains unchanged.

- CP02: One Matching Card
  - Methods: `catPair`
  - Test: [oneCatCardIsRejected](../../src/test/java/domain/CatPairTest.java#L92)
  - input: hand = ["Tacocat"]
  - output: Reject; card is not consumed.

- CP03: Two Matching Cards
  - Methods: `availableCatPairs`, `catPair`
  - Test: [allFiveCatTypesCanFormPairs](../../src/test/java/domain/CatPairTest.java#L44)
  - input: hand = ["Tacocat", "Tacocat"]
  - output: Consume both cards and steal one card.

- CP04: Three Matching Cards
  - Methods: `catPair`
  - Test: [threeCopiesConsumeExactlyTwo](../../src/test/java/domain/CatPairTest.java#L125)
  - input: hand = ["Tacocat", "Tacocat", "Tacocat"]
  - output: Consume exactly two copies.

- CP05: Different Cat Cards
  - Methods: `availableCatPairs`, `catPair`
  - Test: [differentCatsCannotFormPair](../../src/test/java/domain/CatPairTest.java#L110)
  - input: hand = ["Tacocat", "Cattermelon"]
  - output: Reject; the two cards do not form a pair.

- CP06: Empty Target Hand
  - Methods: `catPair`
  - Test: [emptyTargetHandIsRejected](../../src/test/java/domain/CatPairTest.java#L168)
  - input: target hand = []
  - output: Reject without consuming the pair.

- CP07: One Card in Target Hand
  - Methods: `catPair`
  - Test: [allFiveCatTypesCanFormPairs](../../src/test/java/domain/CatPairTest.java#L44)
  - input: target hand = ["Attack"]
  - output: Steal "Attack".

- CP08: Multiple Cards in Target Hand
  - Methods: `catPair`
  - Test: [randomSelectionUsesChosenIndex](../../src/test/java/domain/CatPairTest.java#L144)
  - input: target hand = ["Attack", "Skip", "Favor"]
  - output: Steal one randomly selected card.

- CP09: Invalid Target Seat
  - Methods: `catPair`
  - Test: [invalidTargetSeatsAreRejected](../../src/test/java/domain/CatPairTest.java#L209), [selfTargetIsRejected](../../src/test/java/domain/CatPairTest.java#L188)
  - input: seat = -1, own seat, or out-of-range seat
  - output: Reject; player hands remain unchanged.

- CP10: Invalid Card Type
  - Methods: `catPair`
  - Test: [invalidCardTypeIsRejected](../../src/test/java/domain/CatPairTest.java#L227)
  - input: type = "Skip"
  - output: Reject; non-cat cards cannot form a pair.

- CP11: Turn Preservation
  - Methods: `catPair`
  - Test: [pairDoesNotEndCurrentTurn](../../src/test/java/domain/CatPairTest.java#L263)
  - input: Valid Cat Pair action
  - output: Current player and remaining turns unchanged.

- CP12: Pending Kitten Reinsertion
  - Methods: `catPair`
  - Test: [cannotPlayDuringKittenReinsertion](../../src/test/java/domain/CatPairTest.java#L293)
  - input: Cat Pair attempted during reinsertion
  - output: Reject without consuming cards.

- CP13: Finished Game
  - Methods: `catPair`
  - Test: [cannotPlayAfterGameEnds](../../src/test/java/domain/CatPairTest.java#L334)
  - input: Cat Pair attempted after winner determined
  - output: Reject without changing the game state.

- CP14: CLI Integration
  - Methods: `ConsoleGame.play`
  - Test: [catPairStealsCardThroughConsole](../../src/test/java/ui/ConsoleGameTest.java#L341)
  - input: "pair", valid pair choice, valid target
  - output: Transfer one random card;
            current turn remains available.

- CP15: CLI Missing Pair
  - Methods: `ConsoleGame.play`
  - Test: [missingCatPairAllowsNormalDraw](../../src/test/java/ui/ConsoleGameTest.java#L387)
  - input: "pair" with only one cat card
  - output: Error message;
            player can perform another action.

- CP16: Attack Interaction
  - Methods: `catPair`
  - Test: [pairPreservesAttackTurnDebt](../../src/test/java/domain/CatPairTest.java#L359)
  - input: Player owes two turns and uses Cat Pair
  - output: Two required turns remain.

- CP17: Interrupted CLI Selection
  - Methods: `ConsoleGame.play`
  - Test: [interruptedPairSelectionPreservesHands](../../src/test/java/ui/ConsoleGameTest.java#L430)
  - input: Select pair but stop before selecting target
  - output: No cards are consumed or transferred.

- CP18: `catPair(cat, seat, random)` receives a null random source for an otherwise valid pair. Reject the selection before transferring a card. Implemented in [nullRandomIsRejected](../../src/test/java/domain/CatPairTest.java#L245).

## 6. Testing Strategy

JUnit 5 is used for domain and CLI integration tests.

An injectable Random allows deterministic verification
of the selected card index.

Tests verify:

- Valid cat card types.
- Card count boundaries.
- Card consumption.
- Random transfer.
- Invalid target handling.
- Turn preservation.
- Attack interaction.
- Kitten reinsertion restrictions.
- CLI selection and interruption.

## 7. Expected Result

A valid Cat Pair action consumes exactly two identical
cat cards and transfers one random card from the
selected opponent to the current player.

The draw pile and turn state are unchanged.

Invalid actions do not consume cards or alter the
player hands.
