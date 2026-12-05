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

- TC1: No Attack Card
  - input: hand = ["Skip"], remaining turns = 1
  - output: IllegalStateException; hand and turn unchanged.

- TC2: Exactly One Attack Card
  - input: hand = ["Attack"], remaining turns = 1
  - output: Attack is consumed; next player owes 2 turns.

- TC3: Two Attack Cards
  - input: hand = ["Attack", "Attack"], remaining turns = 1
  - output: Exactly one Attack is consumed.

- TC4: First Required Turn
  - input: remaining turns = 2; player draws one card
  - output: Same player remains active; remaining turns = 1.

- TC5: Last Required Turn
  - input: remaining turns = 1; player draws one card
  - output: Turn advances to the next living player.

- TC6: Skip During Attack
  - input: remaining turns = 2; hand = ["Skip"]
  - output: Skip is consumed; remaining turns = 1;
            same player remains active.

- TC7: Stacked Attack
  - input: remaining turns = 2; hand = ["Attack"]
  - output: Attack is consumed; next player owes 4 turns.

- TC8: Player Elimination
  - input: remaining turns = 2;
           player draws an Exploding Kitten without Defuse
  - output: Player is eliminated; remaining turn debt is canceled.

- TC9: Defuse During Attack
  - input: remaining turns = 2;
           player draws an Exploding Kitten with Defuse
  - output: Turn count is unchanged until reinsertion;
            after reinsertion, remaining turns = 1.

- TC10: Game Finished
  - input: Game has a winner; player attempts Attack
  - output: IllegalStateException; no state changes.

- TC11: CLI Integration
  - input: Player enters "attack", followed by two draws
  - output: The attacked player completes both required turns
            before control returns to the next player.

- TC12: CLI Invalid Action
  - input: Player without Attack enters "attack"
  - output: Error message is displayed;
            the player can still perform a valid action.

- TC13: While holding Attack and Defuse, draw a kitten and attempt Attack before reinserting it. Expect ACTION_BLOCKED, both cards still in hand, the same active player and turn count, and the pending reinsertion still available. Reinserting normally spends only Defuse.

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
