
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

    // Standard cat card types
    private static final List<String> CAT_CARDS = List.of(
            "Tacocat",
            "Cattermelon",
            "Hairy Potato Cat",
            "Beard Cat",
            "Rainbow-Ralphing Cat"
    );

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

    public int getTurnsRemaining() {
        return turnsRemaining;
    }

    // Draw one card and complete one required turn.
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

    // Favor: find opponents who have cards.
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

    // Favor: receive the card selected by an opponent.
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

    // Cat Pair: return all types with at least two copies.
    public List<String> availableCatPairs() {
        requireAction();

        List<String> hand = players.get(current).getHand();
        List<String> pairs = new ArrayList<>();

        for (String cat : CAT_CARDS) {
            if (Collections.frequency(hand, cat) >= 2) {
                pairs.add(cat);
            }
        }

        return pairs;
    }

    // Cat Pair: find living opponents holding cards.
    public List<Integer> catPairTargets() {
        requireAction();

        List<Integer> targets = new ArrayList<>();

        for (int seat = 0; seat < players.size(); seat++) {
            Player target = players.get(seat);

            if (seat != current
                    && target.isAlive()
                    && !target.getHand().isEmpty()) {
                targets.add(seat);
            }
        }

        return targets;
    }

    // Play Cat Pair with a standard random generator.
    public String catPair(String catType, int targetSeat) {
        return catPair(catType, targetSeat, new Random());
    }

    // Play two identical cat cards to steal a random card.
    // An injectable Random allows deterministic JUnit tests.
    public String catPair(
            String catType, int targetSeat, Random random) {

        requireAction();

        if (random == null) {
            throw new IllegalArgumentException(
                    "Random must not be null"
            );
        }

        if (!CAT_CARDS.contains(catType)) {
            throw new IllegalArgumentException(
                    "Invalid cat card type"
            );
        }

        Player actor = players.get(current);

        if (Collections.frequency(actor.getHand(), catType) < 2) {
            throw new IllegalStateException(
                    "Need two matching cat cards"
            );
        }

        if (!catPairTargets().contains(targetSeat)) {
            throw new IllegalArgumentException(
                    "Choose an opponent with a card"
            );
        }

        Player target = players.get(targetSeat);

        // Validate and choose the index before consuming cards.
        int cardIndex = random.nextInt(target.getHand().size());

        actor.spend(catType);
        actor.spend(catType);

        String stolen = target.giveCardAt(cardIndex);
        actor.receive(stolen);

        // Cat Pair does not finish the turn.
        return stolen;
    }

    // Soundcheck: count kittens among the top five cards.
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

    // Second Chance: move the top card to the bottom.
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

    // Attack: transfer required turns to the next player.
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

    // Skip completes one required turn.
    public void skip() {
        requireAction();

        if (!players.get(current).spend("Skip")) {
            throw new IllegalStateException("No Skip card");
        }

        finishTurn();
    }

    // Reveal up to three upcoming cards.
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

    public void shuffle() {
        shuffle(new Random());
    }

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

    // Reinsert an Exploding Kitten after Defuse.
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

        finishTurn();
    }

    // Reject actions after the game ends or during reinsertion.
    private void requireAction() {
        if (win.isGameOver() || reinsertion) {
            throw new IllegalStateException(
                    "Game finished or kitten needs reinsertion"
            );
        }
    }

    // Finish one required turn while respecting Attack debt.
    private void finishTurn() {
        Player player = players.get(current);

        if (!player.isAlive()) {
            turnsRemaining = 1;
            underAttack = false;
            advance();
            return;
        }

        if (turnsRemaining > 1) {
            turnsRemaining--;
            return;
        }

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
