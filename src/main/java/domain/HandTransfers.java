package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import static domain.GameActionException.Reason.*;

/** Resolves transfers between the acting player and a living opponent. */
final class HandTransfers {
    static final int PAIR_SIZE = 2;
    private static final List<String> CAT_CARDS = List.of(
            "Tacocat", "Cattermelon", "Hairy Potato Cat", "Beard Cat", "Rainbow-Ralphing Cat");

    private final List<Player> players;

    HandTransfers(List<Player> players) {
        this.players = players;
    }

    static boolean isCat(String card) {
        return CAT_CARDS.contains(card);
    }

    List<String> pairs(Player actor) {
        List<String> hand = actor.getHand();
        List<String> pairs = new ArrayList<>();
        for (String cat : CAT_CARDS) {
            if (Collections.frequency(hand, cat) >= PAIR_SIZE) {
                pairs.add(cat);
            }
        }
        return pairs;
    }

    List<Integer> targets(Player actor) {
        List<Integer> targets = new ArrayList<>();
        for (int seat = 0; seat < players.size(); seat++) {
            Player target = players.get(seat);
            if (target != actor && target.isAlive() && !target.getHand().isEmpty()) {
                targets.add(seat);
            }
        }
        return targets;
    }

    void requireFavor(Player actor) {
        if (!actor.getHand().contains("Favor")) {
            throw new GameActionException(NO_FAVOR);
        }
    }

    void favor(Player actor, int targetSeat, int cardIndex) {
        requireFavor(actor);
        Player donor = opponent(actor, targetSeat);
        if (cardIndex < 0 || cardIndex >= donor.getHand().size()) {
            throw new IllegalArgumentException("Card outside target hand");
        }
        actor.spend("Favor");
        actor.receive(donor.giveCardAt(cardIndex));
    }

    String steal(Player actor, String cat, int targetSeat, Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Random must not be null");
        }
        requirePair(actor, cat);
        Player target = opponent(actor, targetSeat);
        int index = random.nextInt(target.getHand().size());
        actor.spend(cat);
        actor.spend(cat);
        String stolen = target.giveCardAt(index);
        actor.receive(stolen);
        return stolen;
    }

    private void requirePair(Player actor, String cat) {
        if (!isCat(cat)) {
            throw new IllegalArgumentException("Invalid cat card type");
        }
        if (Collections.frequency(actor.getHand(), cat) < PAIR_SIZE) {
            throw new GameActionException(NEED_PAIR);
        }
    }

    private Player opponent(Player actor, int seat) {
        if (!targets(actor).contains(seat)) {
            throw new IllegalArgumentException("Choose an opponent with a card");
        }
        return players.get(seat);
    }
}
