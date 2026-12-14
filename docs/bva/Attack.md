# Attack – Boundary Value Analysis

## 1. Feature Description

Attack is an action card in Exploding Kittens.

When a player plays Attack, the card is consumed and the
current player's turn ends immediately.

The next living player must complete two turns instead of one.

If a player who is already under attack plays another Attack,
the remaining turn debt is transferred to the next player
with two additional turns.

## 2. Input Parameters

- Number of Attack cards in the current player's hand.
- Number of required turns remaining.
- Number of living players.
- Whether the game is active.
- Whether an Exploding Kitten is awaiting reinsertion.

## 3. Boundary Identification

### Attack Card Count

- 0 cards: Invalid action.
- 1 card: Valid action; one Attack is consumed.
- 2 cards: Valid action; exactly one Attack is consumed.

### Remaining Turns

- 1 turn: A normal draw or Skip completes the turn.
- 2 turns: The first draw or Skip leaves one turn remaining.
- 3 or more turns: The player must continue until all turns are completed.

### Game State

- Active game: Attack is allowed when the player owns the card.
- Kitten reinsertion pending: Attack is rejected.
- Game finished: Attack is rejected.

## 4. BVA Step 4: Test Cases

- AT01: No Attack Card
  - Methods: `Game.attack`
  - Test: [missingAttackDoesNotChangeTurn](../../src/test/java/domain/AttackTest.java#L118)
  - input: hand = ["Skip"], remaining turns = 1
  - output: IllegalStateException; hand and turn unchanged.

- AT02: Exactly One Attack Card
  - Methods: `Game.attack`
  - Test: [attackGivesNextPlayerTwoTurns](../../src/test/java/domain/AttackTest.java#L24)
  - input: hand = ["Attack"], remaining turns = 1
  - output: Attack is consumed; next player owes 2 turns.

- AT03: Two Attack Cards
  - Methods: `Game.attack`
  - Test: [playingOneOfTwoAttacksLeavesTheOtherInHand](../../src/test/java/domain/AttackTest.java#L216)
  - input: hand = ["Attack", "Attack"], remaining turns = 1
  - output: Exactly one Attack is consumed.

- AT04: First Required Turn
  - Methods: `Game.draw`
  - Test: [firstDrawKeepsAttackedPlayerActive](../../src/test/java/domain/AttackTest.java#L40)
  - input: remaining turns = 2; player draws one card
  - output: Same player remains active; remaining turns = 1.

- AT05: Last Required Turn
  - Methods: `Game.draw`
  - Test: [secondDrawCompletesAttack](../../src/test/java/domain/AttackTest.java#L59)
  - input: remaining turns = 1; player draws one card
  - output: Turn advances to the next living player.

- AT06: Skip During Attack
  - Methods: `Game.skip`
  - Test: [skipConsumesOnlyOneRequiredTurn](../../src/test/java/domain/AttackTest.java#L79)
  - input: remaining turns = 2; hand = ["Skip"]
  - output: Skip is consumed; remaining turns = 1;
            same player remains active.

- AT07: Stacked Attack
  - Methods: `Game.attack`
  - Test: [attacksCanStack](../../src/test/java/domain/AttackTest.java#L99)
  - input: remaining turns = 2; hand = ["Attack"]
  - output: Attack is consumed; next player owes 4 turns.

- AT08: Player Elimination
  - Methods: `Game.draw`
  - Test: [eliminationCancelsRemainingAttackTurns](../../src/test/java/domain/AttackTest.java#L139)
  - input: remaining turns = 2;
           player draws an Exploding Kitten without Defuse
  - output: Player is eliminated; remaining turn debt is canceled.

- AT09: Defuse During Attack
  - Methods: `Game.reinsertKitten`
  - Test: [defuseCompletesOnlyOneAttackTurn](../../src/test/java/domain/AttackTest.java#L159)
  - input: remaining turns = 2;
           player draws an Exploding Kitten with Defuse
  - output: Turn count is unchanged until reinsertion;
            after reinsertion, remaining turns = 1.

- AT10: Game Finished
  - Methods: `Game.attack`
  - Test: [cannotAttackAfterGameEnds](../../src/test/java/domain/AttackTest.java#L198)
  - input: Game has a winner; player attempts Attack
  - output: IllegalStateException; no state changes.

- AT11: CLI Integration
  - Methods: `ConsoleGame.play`
  - Test: [attackRequiresTwoTurnsThroughConsole](../../src/test/java/ui/ConsoleGameTest.java#L298)
  - input: Player enters "attack", followed by two draws
  - output: The attacked player completes both required turns
            before control returns to the next player.

- AT12: CLI Invalid Action
  - Methods: `ConsoleGame.play`
  - Test: [missingAttackAllowsPlayerToRetry](../../src/test/java/ui/ConsoleGameTest.java#L323)
  - input: Player without Attack enters "attack"
  - output: Error message is displayed;
            the player can still perform a valid action.

- AT13: While holding Attack and Defuse, draw a kitten and attempt Attack before reinserting it. Expect ACTION_BLOCKED, both cards still in hand, the same active player and turn count, and the pending reinsertion still available. Reinserting normally spends only Defuse.
  - Methods: `Game.attack`
  - Test: [attackMustWaitForKittenReinsertion](../../src/test/java/domain/AttackTest.java#L180)

## 5. Testing Strategy

JUnit 5 tests verify the Attack turn-management behavior.

Tests cover:

- Missing and valid Attack cards.
- Normal and additional turns.
- Attack stacking.
- Skip during an Attack.
- Elimination and Defuse handling.
- CLI command execution.
- Invalid game states.

The tests verify the active player, remaining turn count,
card consumption, and resulting hand contents.

## 6. Expected Result

Attack transfers turn obligations to the next living player.

The turn counter must correctly handle normal draws, Skip,
stacked attacks, elimination, and Defuse reinsertion.

Invalid actions must not consume a card or change the turn.

## Last owed turn

When Skip reduces an Attack from two owed turns to one, another Attack transfers three turns to the next living player. The pile stays intact. See [attackingOnTheLastOwedTurnTransfersThreeTurns](../../src/test/java/domain/AttackTest.java#L227).
