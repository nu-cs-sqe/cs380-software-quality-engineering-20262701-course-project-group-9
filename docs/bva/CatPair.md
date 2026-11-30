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

- TC1: Zero Matching Cards
  - input: hand = ["Skip"], cat = "Tacocat"
  - output: Reject; hand remains unchanged.

- TC2: One Matching Card
  - input: hand = ["Tacocat"]
  - output: Reject; card is not consumed.

- TC3: Two Matching Cards
  - input: hand = ["Tacocat", "Tacocat"]
  - output: Consume both cards and steal one card.

- TC4: Three Matching Cards
  - input: hand = ["Tacocat", "Tacocat", "Tacocat"]
  - output: Consume exactly two copies.

- TC5: Different Cat Cards
  - input: hand = ["Tacocat", "Cattermelon"]
  - output: Reject; the two cards do not form a pair.

- TC6: Empty Target Hand
  - input: target hand = []
  - output: Reject without consuming the pair.

- TC7: One Card in Target Hand
  - input: target hand = ["Attack"]
  - output: Steal "Attack".

- TC8: Multiple Cards in Target Hand
  - input: target hand = ["Attack", "Skip", "Favor"]
  - output: Steal one randomly selected card.

- TC9: Invalid Target Seat
  - input: seat = -1, own seat, or out-of-range seat
  - output: Reject; player hands remain unchanged.

- TC10: Invalid Card Type
  - input: type = "Skip"
  - output: Reject; non-cat cards cannot form a pair.

- TC11: Turn Preservation
  - input: Valid Cat Pair action
  - output: Current player and remaining turns unchanged.

- TC12: Pending Kitten Reinsertion
  - input: Cat Pair attempted during reinsertion
  - output: Reject without consuming cards.

- TC13: Finished Game
  - input: Cat Pair attempted after winner determined
  - output: Reject without changing the game state.

- TC14: CLI Integration
  - input: "pair", valid pair choice, valid target
  - output: Transfer one random card;
            current turn remains available.

- TC15: CLI Missing Pair
  - input: "pair" with only one cat card
  - output: Error message;
            player can perform another action.

- TC16: Attack Interaction
  - input: Player owes two turns and uses Cat Pair
  - output: Two required turns remain.

- TC17: Interrupted CLI Selection
  - input: Select pair but stop before selecting target
  - output: No cards are consumed or transferred.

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
