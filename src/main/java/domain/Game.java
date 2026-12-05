
package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import static domain.GameActionException.Reason.*;

public final class Game {
    private final List<Player> players;
    private final List<String> deck;
    private final WinCondition win;

    private int current;
    private boolean reinsertion;
    private long actionVersion;
    private static final String NOPE = "Nope";

    @FunctionalInterface
    private interface CardEffect {
        ActionResult play(PendingAction pending, int favorIndex);
    }

    public enum Action {
        ATTACK("Attack", NO_ATTACK, perform(Game::attack)),
        SKIP("Skip", NO_SKIP, perform(Game::skip)),
        SHUFFLE("Shuffle", NO_SHUFFLE, perform(Game::shuffle)),
        FUTURE("See the Future", NO_FUTURE,
                (pending, index) -> ActionResult.revealed(pending.game().seeTheFuture())),
        FAVOR("Favor", NO_FAVOR, PendingAction::transfer),
        SECOND("Second Chance", NO_SECOND, perform(Game::secondChance)),
        SOUNDCHECK("Soundcheck", NO_SOUNDCHECK,
                (pending, index) -> ActionResult.countedKittens(pending.game().soundcheck())),
        CAT_PAIR("Cat Pair", NEED_PAIR, PendingAction::transfer);

        private final String card;
        private final GameActionException.Reason missing;
        private final CardEffect effect;

        Action(String card, GameActionException.Reason missing, CardEffect effect) {
            this.card = card;
            this.missing = missing;
            this.effect = effect;
        }

        private static CardEffect perform(Consumer<Game> move) {
            return (pending, index) -> {
                move.accept(pending.game());
                return ActionResult.completed();
            };
        }
    }

    public static final class ActionResult {
        private final boolean canceled;
        private final List<String> futureCards;
        private final int kittenCount;
        private final Optional<String> stolenCard;

        private ActionResult(boolean canceled, List<String> futureCards, int kittenCount, Optional<String> stolenCard) {
            this.canceled = canceled;
            this.futureCards = List.copyOf(futureCards);
            this.kittenCount = kittenCount;
            this.stolenCard = stolenCard;
        }

        private static ActionResult completed() {
            return new ActionResult(false, List.of(), 0, Optional.empty());
        }

        private static ActionResult canceled() {
            return new ActionResult(true, List.of(), 0, Optional.empty());
        }

        private static ActionResult revealed(List<String> cards) {
            return new ActionResult(false, cards, 0, Optional.empty());
        }

        private static ActionResult countedKittens(int count) {
            return new ActionResult(false, List.of(), count, Optional.empty());
        }

        private static ActionResult stole(String card) {
            return new ActionResult(false, List.of(), 0, Optional.ofNullable(card));
        }

        public boolean isCanceled() {
            return canceled;
        }

        public List<String> getFutureCards() {
            return futureCards;
        }

        public int getKittenCount() {
            return kittenCount;
        }

        public Optional<String> getStolenCard() {
            return stolenCard;
        }
    }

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

    public boolean wonByCatPair() {
        return win.wonByCatPair();
    }

    public boolean needsReinsertion() {
        return reinsertion;
    }

    public int getTurnsRemaining() {
        return turnsRemaining;
    }

    public PendingAction declareAction(Action action) {
        if (action == null || action == Action.FAVOR || action == Action.CAT_PAIR) {
            throw new GameActionException(INVALID_ACTION);
        }
        return new PendingAction(action, action.card, -1);
    }

    public PendingAction declareFavor(int targetSeat) {
        return new PendingAction(Action.FAVOR, Action.FAVOR.card, targetSeat);
    }

    public PendingAction declareCatPair(String cat, int targetSeat) {
        if (cat == null || !CAT_CARDS.contains(cat)) {
            throw new GameActionException(INVALID_ACTION);
        }
        return new PendingAction(Action.CAT_PAIR, cat, targetSeat);
    }

    /** A validated declaration. Responses are staged by the caller until resolution. */
    public final class PendingAction {
        private final Action action;
        private final String card;
        private final int targetSeat;
        private final long version;

        private PendingAction(Action action, String card, int targetSeat) {
            requireAction();
            this.action = action;
            this.card = card;
            this.targetSeat = targetSeat;
            this.version = actionVersion;
            if (Collections.frequency(players.get(current).getHand(), card) < cardCost()) {
                throw new GameActionException(action.missing);
            }
            if (action == Action.SECOND && deck.isEmpty()) {
                throw new GameActionException(EMPTY_PILE);
            }
            if ((action == Action.FAVOR || action == Action.CAT_PAIR) && !catPairTargets().contains(targetSeat)) {
                throw new GameActionException(INVALID_TARGET);
            }
        }

        public String getCard() {
            return card;
        }

        private int cardCost() {
            return action == Action.CAT_PAIR ? 2 : 1;
        }

        /** Validates all responses without spending any cards. Seats are zero-based. */
        public void validateResponses(List<Integer> responses) {
            requireAction();
            if (version != actionVersion) {
                throw new GameActionException(STALE_ACTION);
            }
            int[] remaining = new int[players.size()];
            for (int seat = 0; seat < players.size(); seat++) {
                remaining[seat] = Collections.frequency(players.get(seat).getHand(), NOPE);
            }
            for (Integer seat : responses) {
                if (seat == null || seat < 0 || seat >= players.size() || !players.get(seat).isAlive()) {
                    throw new GameActionException(INVALID_RESPONDER);
                }
                if (remaining[seat]-- == 0) {
                    throw new GameActionException(NO_NOPE);
                }
            }
        }

        /** Returns the donor's choices after the staged Nopes, for the donor's private prompt. */
        public List<String> favorChoices(List<Integer> responses) {
            validateResponses(responses);
            if (action != Action.FAVOR || isCanceledBy(responses)) {
                throw new GameActionException(INVALID_ACTION);
            }
            return remainingTargetHand(responses);
        }

        private List<String> remainingTargetHand(List<Integer> responses) {
            List<String> hand = players.get(targetSeat).getHand();
            for (int count = Collections.frequency(responses, targetSeat); count > 0; count--) {
                hand.remove(NOPE);
            }
            return hand;
        }

        public ActionResult resolve(List<Integer> responses) {
            return resolve(responses, -1);
        }

        /** The Favor index refers to the projected hand after spending the responses. */
        public ActionResult resolve(List<Integer> responses, int favorIndex) {
            List<Integer> chain = new ArrayList<>(responses);
            validateResponses(chain);
            boolean canceled = isCanceledBy(chain);
            if (!canceled && action == Action.FAVOR) {
                int choices = remainingTargetHand(chain).size();
                if (choices == 0 ? favorIndex != -1 : favorIndex < 0 || favorIndex >= choices) {
                    throw new GameActionException(INVALID_CARD);
                }
            }
            for (int seat : chain) {
                players.get(seat).spend(NOPE);
            }
            if (canceled) {
                spendDeclaredCards();
                return ActionResult.canceled();
            }
            return action.effect.play(this, favorIndex);
        }

        /** Reports whether the staged Nopes cancel this action, without spending any cards. */
        public boolean isCanceledBy(List<Integer> responses) {
            return responses.size() % 2 != 0;
        }

        private void spendDeclaredCards() {
            for (int copy = 0; copy < cardCost(); copy++) {
                players.get(current).spend(card);
            }
            actionVersion++;
        }

        private Game game() {
            return Game.this;
        }

        private ActionResult transfer(int favorIndex) {
            // The target may have spent their entire hand on responses.
            if (players.get(targetSeat).getHand().isEmpty()) {
                spendDeclaredCards();
            } else if (action == Action.FAVOR) {
                favor(targetSeat, favorIndex);
            } else {
                return ActionResult.stole(catPair(card, targetSeat));
            }
            return ActionResult.completed();
        }
    }

    // Draw one card and complete one required turn.
    public void draw() {
        requireAction();

        if (deck.isEmpty()) {
            throw new GameActionException(GameActionException.Reason.EMPTY_PILE);
        }

        String card = deck.remove(0);
        actionVersion++;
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
            throw new GameActionException(GameActionException.Reason.NO_FAVOR);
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
        actionVersion++;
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
            throw new GameActionException(GameActionException.Reason.NEED_PAIR);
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
        win.recordCatPairSteal(actor);
        actionVersion++;
        return stolen;
    }

    // Soundcheck: count kittens among the top five cards.
    public int soundcheck() {
        requireAction();

        if (!players.get(current).spend("Soundcheck")) {
            throw new GameActionException(GameActionException.Reason.NO_SOUNDCHECK);
        }

        int end = Math.min(5, deck.size());
        actionVersion++;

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
            throw new GameActionException(GameActionException.Reason.NO_SECOND);
        }

        if (deck.isEmpty()) {
            throw new GameActionException(GameActionException.Reason.EMPTY_PILE);
        }

        player.spend("Second Chance");

        String topCard = deck.remove(0);
        deck.add(topCard);
        actionVersion++;
    }

    // Attack: transfer required turns to the next player.
    public void attack() {
        requireAction();

        Player player = players.get(current);

        if (!player.spend("Attack")) {
            throw new GameActionException(GameActionException.Reason.NO_ATTACK);
        }

        int targetTurns = underAttack
                ? turnsRemaining + 2
                : 2;

        advance();

        turnsRemaining = targetTurns;
        underAttack = true;
        actionVersion++;
    }

    // Skip completes one required turn.
    public void skip() {
        requireAction();

        if (!players.get(current).spend("Skip")) {
            throw new GameActionException(GameActionException.Reason.NO_SKIP);
        }

        finishTurn();
        actionVersion++;
    }

    // Reveal up to three upcoming cards.
    public List<String> seeTheFuture() {
        requireAction();

        Player player = players.get(current);

        if (!player.spend("See the Future")) {
            throw new GameActionException(GameActionException.Reason.NO_FUTURE);
        }

        int numberOfCards = Math.min(3, deck.size());
        actionVersion++;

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
            throw new GameActionException(GameActionException.Reason.NO_SHUFFLE);
        }

        Collections.shuffle(deck, random);
        actionVersion++;
    }

    // Reinsert an Exploding Kitten after Defuse.
    public void reinsertKitten(int position) {
        if (!reinsertion) {
            throw new GameActionException(GameActionException.Reason.NO_KITTEN);
        }

        if (position < 0 || position > deck.size()) {
            throw new IllegalArgumentException(
                    "Position outside draw pile"
            );
        }

        players.get(current).spend("Defuse");

        deck.add(position, "Exploding Kitten");
        reinsertion = false;
        actionVersion++;

        finishTurn();
    }

    // Reject actions after the game ends or during reinsertion.
    private void requireAction() {
        if (win.isGameOver() || reinsertion) {
            throw new GameActionException(GameActionException.Reason.ACTION_BLOCKED);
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
