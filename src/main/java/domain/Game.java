
package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

public final class Game {
    private final List<Player> players;
    private final List<String> deck;
    private final WinCondition win;

    private int current;
    private boolean reinsertion;

    // Attack card state
    private int turnsRemaining = 1;
    private boolean underAttack;

    public Game(List<Player> players, List<String> deck, int start) {
        new PlayerSetup(players.size());
        new TurnInitialization(players.size(), start);

        this.players = players.stream()
                .map(Game::copyPlayer)
                .collect(Collectors.toList());

        if (this.players.stream().anyMatch(player -> !player.isAlive())) {
            throw new IllegalArgumentException("Start with living players");
        }

        this.deck = new DeckSetup(deck).getCards();
        current = start;
        win = new WinCondition(this.players);
    }

    public Game(GameSetup setup) {
        this(
                setup.getPlayers(),
                setup.getDrawPile(),
                setup.getCurrentPlayerIndex()
        );
    }

    public Player getCurrentPlayer() {
        return copyPlayer(players.get(current));
    }

    public List<Player> getPlayers() {
        return players.stream()
                .map(Game::copyPlayer)
                .collect(Collectors.toList());
    }

    public int getDrawPileSize() {
        return deck.size();
    }

    public Optional<Player> getWinner() {
        return win.getWinner().map(Game::copyPlayer);
    }

    public boolean needsReinsertion() {
        return reinsertion;
    }

    // Number of turns the current player still owes.
    public int getTurnsRemaining() {
        return turnsRemaining;
    }

    // Draw a card and complete one required turn.
    public void draw() {
        requireAction();

        if (deck.isEmpty()) {
            throw new IllegalStateException("Draw pile is empty");
        }

        String card = deck.remove(0);
        Player player = players.get(current);

        if ("Exploding Kitten".equals(card)) {
            if (player.getHand().contains("Defuse")) {
                reinsertion = true;
                return;
            }

            player.eliminate();
        } else {
            player.receive(card);
        }

        finishTurn();
    }

    // Return opponents who can give a card.
    public List<Integer> favorTargets() {
        requireAction();

        if (!players.get(current).getHand().contains("Favor")) {
            throw new IllegalStateException("No Favor card");
        }

        List<Integer> seats = new ArrayList<>();

        for (int seat = 0; seat < players.size(); seat++) {
            Player target = players.get(seat);

            if (seat != current
                    && target.isAlive()
                    && !target.getHand().isEmpty()) {
                seats.add(seat);
            }
        }

        return seats;
    }

    // Take a card selected by the target player.
    public void favor(int targetSeat, int cardIndex) {
        if (!favorTargets().contains(targetSeat)) {
            throw new IllegalArgumentException(
                    "Choose an opponent with a card"
            );
        }

        Player target = players.get(targetSeat);

        if (cardIndex < 0 || cardIndex >= target.getHand().size()) {
            throw new IllegalArgumentException(
                    "Card outside target hand"
            );
        }

        Player actor = players.get(current);

        actor.spend("Favor");
        actor.receive(target.giveCardAt(cardIndex));
    }

    // Count Exploding Kittens in the top five cards.
    public int soundcheck() {
        requireAction();

        if (!players.get(current).spend("Soundcheck")) {
            throw new IllegalStateException("No Soundcheck card");
        }

        int end = Math.min(5, deck.size());

        return Collections.frequency(
                deck.subList(0, end),
                "Exploding Kitten"
        );
    }

    // Move the top card to the bottom of the draw pile.
    public void secondChance() {
        requireAction();

        Player player = players.get(current);

        if (!player.getHand().contains("Second Chance")) {
            throw new IllegalStateException(
                    "No Second Chance card"
            );
        }

        if (deck.isEmpty()) {
            throw new IllegalStateException(
                    "Draw pile is empty"
            );
        }

        player.spend("Second Chance");

        String topCard = deck.remove(0);
        deck.add(topCard);
    }

    // Attack ends the current player's turn and gives
    // the next player two required turns.
    //
    // If already under attack, the remaining turn debt
    // is transferred with two additional turns.
    public void attack() {
        requireAction();

        Player player = players.get(current);

        if (!player.spend("Attack")) {
            throw new IllegalStateException("No Attack card");
        }

        int targetTurns = underAttack
                ? turnsRemaining + 2
                : 2;

        advance();

        turnsRemaining = targetTurns;
        underAttack = true;
    }

    // Skip completes one required turn without drawing.
    public void skip() {
        requireAction();

        if (!players.get(current).spend("Skip")) {
            throw new IllegalStateException("No Skip card");
        }

        finishTurn();
    }

    // Reveal up to three cards from the top of the deck.
    public List<String> seeTheFuture() {
        requireAction();

        Player player = players.get(current);

        if (!player.spend("See the Future")) {
            throw new IllegalStateException(
                    "No See the Future card"
            );
        }

        int numberOfCards = Math.min(3, deck.size());

        return new ArrayList<>(
                deck.subList(0, numberOfCards)
        );
    }

    // Shuffle using a new Random instance.
    public void shuffle() {
        shuffle(new Random());
    }

    // Shuffle with an injectable Random for testing.
    public void shuffle(Random random) {
        requireAction();

        if (random == null) {
            throw new IllegalArgumentException(
                    "Random must not be null"
            );
        }

        Player player = players.get(current);

        if (!player.spend("Shuffle")) {
            throw new IllegalStateException(
                    "No Shuffle card"
            );
        }

        Collections.shuffle(deck, random);
    }

    // Reinsert a Defused Exploding Kitten.
    public void reinsertKitten(int position) {
        if (!reinsertion) {
            throw new IllegalStateException(
                    "No kitten to reinsert"
            );
        }

        if (position < 0 || position > deck.size()) {
            throw new IllegalArgumentException(
                    "Position outside draw pile"
            );
        }

        players.get(current).spend("Defuse");

        deck.add(position, "Exploding Kitten");
        reinsertion = false;

        // Reinsertion completes one required turn.
        finishTurn();
    }

    // Check whether the current player may take an action.
    private void requireAction() {
        if (win.isGameOver() || reinsertion) {
            throw new IllegalStateException(
                    "Game finished or kitten needs reinsertion"
            );
        }
    }

    // Complete one required turn.
    //
    // During an Attack, the same player stays active
    // until all required turns have been completed.
    private void finishTurn() {
        Player player = players.get(current);

        // Elimination cancels any remaining attack turns.
        if (!player.isAlive()) {
            turnsRemaining = 1;
            underAttack = false;
            advance();
            return;
        }

        // The player still owes additional turns.
        if (turnsRemaining > 1) {
            turnsRemaining--;
            return;
        }

        // All required turns are finished.
        turnsRemaining = 1;
        underAttack = false;
        advance();
    }

    // Move to the next living player.
    private void advance() {
        do {
            current = (current + 1) % players.size();
        } while (!players.get(current).isAlive());
    }

    // Create a defensive copy of a player.
    private static Player copyPlayer(Player source) {
        Player copy = new Player(
                source.getId(),
                source.getName(),
                source.getHand()
        );

        if (!source.isAlive()) {
            copy.eliminate();
        }

        return copy;
    }
}
