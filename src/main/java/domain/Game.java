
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
    private final DrawPile pile;
    private final TurnOrder turns;
    private final HandTransfers transfers;
    private final NopeResponses nopes;
    private final WinCondition win;
    private long actionVersion;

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

    public Game(List<Player> players, List<String> deck, int start) {
        new PlayerSetup(players.size());
        new TurnInitialization(players.size(), start);
        this.players = players.stream().map(Player::copy).collect(Collectors.toList());
        if (this.players.stream().anyMatch(player -> !player.isAlive())) {
            throw new IllegalArgumentException("Start with living players");
        }
        pile = new DrawPile(deck);
        turns = new TurnOrder(this.players, start);
        transfers = new HandTransfers(this.players);
        nopes = new NopeResponses(this.players);
        win = new WinCondition(this.players);
    }

    public Game(GameSetup setup) {
        this(setup.getPlayers(), setup.getDrawPile(), setup.getCurrentPlayerIndex());
    }

    public Player getCurrentPlayer() {
        return turns.current().copy();
    }

    public List<Player> getPlayers() {
        return players.stream().map(Player::copy).collect(Collectors.toList());
    }

    public int getDrawPileSize() {
        return pile.size();
    }

    public Optional<Player> getWinner() {
        return win.getWinner().map(Player::copy);
    }

    public boolean wonByCatPair() {
        return win.wonByCatPair();
    }

    public boolean needsReinsertion() {
        return pile.needsReinsertion();
    }

    public int getTurnsRemaining() {
        return turns.remaining();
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
        if (cat == null || !HandTransfers.isCat(cat)) {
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
            if (Collections.frequency(turns.current().getHand(), card) < cardCost()) {
                throw new GameActionException(action.missing);
            }
            if (action == Action.SECOND) {
                pile.requireCard();
            }
            if ((action == Action.FAVOR || action == Action.CAT_PAIR)
                    && !transfers.targets(turns.current()).contains(targetSeat)) {
                throw new GameActionException(INVALID_TARGET);
            }
        }

        public String getCard() {
            return card;
        }

        private int cardCost() {
            return action == Action.CAT_PAIR ? HandTransfers.PAIR_SIZE : 1;
        }

        /** Validates all responses without spending any cards. Seats are zero-based. */
        public void validateResponses(List<Integer> responses) {
            requireAction();
            if (version != actionVersion) {
                throw new GameActionException(STALE_ACTION);
            }
            nopes.validate(responses);
        }

        public List<String> favorChoices(List<Integer> responses) {
            validateResponses(responses);
            if (action != Action.FAVOR || isCanceledBy(responses)) {
                throw new GameActionException(INVALID_ACTION);
            }
            return nopes.remainingHand(targetSeat, responses);
        }

        public ActionResult resolve(List<Integer> responses) {
            return resolve(responses, -1);
        }

        /** Validate the donor's projected hand before committing any responses. */
        public ActionResult resolve(List<Integer> responses, int favorIndex) {
            List<Integer> chain = new ArrayList<>(responses);
            validateResponses(chain);
            boolean canceled = isCanceledBy(chain);
            if (!canceled && action == Action.FAVOR) {
                validateFavorChoice(chain, favorIndex);
            }
            nopes.spend(chain);
            if (canceled) {
                spendDeclaredCards();
                return ActionResult.canceled();
            }
            return action.effect.play(this, favorIndex);
        }

        private void validateFavorChoice(List<Integer> responses, int index) {
            int choices = nopes.remainingHand(targetSeat, responses).size();
            if (choices == 0 ? index != -1 : index < 0 || index >= choices) {
                throw new GameActionException(INVALID_CARD);
            }
        }

        /** Reports whether the staged Nopes cancel this action, without spending any cards. */
        public boolean isCanceledBy(List<Integer> responses) {
            return responses.size() % 2 != 0;
        }

        private void spendDeclaredCards() {
            for (int copy = 0; copy < cardCost(); copy++) {
                turns.current().spend(card);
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

    public void draw() {
        requireAction();
        pile.drawFor(turns.current());
        actionVersion++;
        if (!pile.needsReinsertion()) {
            turns.finishTurn();
        }
    }

    public void reinsertKitten(int position) {
        pile.reinsertKitten(turns.current(), position);
        actionVersion++;
        turns.finishTurn();
    }

    public List<Integer> favorTargets() {
        requireAction();
        transfers.requireFavor(turns.current());
        return transfers.targets(turns.current());
    }

    public void favor(int targetSeat, int cardIndex) {
        requireAction();
        transfers.favor(turns.current(), targetSeat, cardIndex);
        actionVersion++;
    }

    public List<String> availableCatPairs() {
        requireAction();
        return transfers.pairs(turns.current());
    }

    public List<Integer> catPairTargets() {
        requireAction();
        return transfers.targets(turns.current());
    }

    public String catPair(String catType, int targetSeat) {
        return catPair(catType, targetSeat, new Random());
    }

    public String catPair(String catType, int targetSeat, Random random) {
        requireAction();
        Player actor = turns.current();
        String stolen = transfers.steal(actor, catType, targetSeat, random);
        win.recordCatPairSteal(actor);
        actionVersion++;
        return stolen;
    }

    public int soundcheck() {
        playCard(Action.SOUNDCHECK);
        return pile.soundcheck();
    }

    public void secondChance() {
        requireAction();
        Player player = turns.current();
        if (!player.getHand().contains(Action.SECOND.card)) {
            throw new GameActionException(NO_SECOND);
        }
        pile.requireCard();
        player.spend(Action.SECOND.card);
        pile.moveTopToBottom();
        actionVersion++;
    }

    public void attack() {
        playCard(Action.ATTACK);
        turns.attack();
    }

    public void skip() {
        playCard(Action.SKIP);
        turns.finishTurn();
    }

    public List<String> seeTheFuture() {
        playCard(Action.FUTURE);
        return pile.seeTheFuture();
    }

    public void shuffle() {
        shuffle(new Random());
    }

    public void shuffle(Random random) {
        requireAction();
        if (random == null) {
            throw new IllegalArgumentException("Random must not be null");
        }
        spendCard(Action.SHUFFLE);
        pile.shuffle(random);
    }

    private void playCard(Action action) {
        requireAction();
        spendCard(action);
    }

    private void spendCard(Action action) {
        if (!turns.current().spend(action.card)) {
            throw new GameActionException(action.missing);
        }
        actionVersion++;
    }

    private void requireAction() {
        if (win.isGameOver() || pile.needsReinsertion()) {
            throw new GameActionException(ACTION_BLOCKED);
        }
    }
}
