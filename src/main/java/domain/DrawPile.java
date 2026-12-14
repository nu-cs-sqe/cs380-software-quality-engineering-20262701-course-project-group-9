package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import static domain.GameActionException.Reason.*;

/** Owns the draw order, including a kitten waiting to be reinserted. */
final class DrawPile {
    private static final String KITTEN = "Exploding Kitten";
    private static final String DEFUSE = "Defuse";
    private static final int SOUNDCHECK_DEPTH = 5;
    private static final int FUTURE_DEPTH = 2;

    private final List<String> cards;
    private boolean awaitingReinsertion;

    DrawPile(List<String> deck) {
        cards = new DeckSetup(deck).getCards();
    }

    int size() {
        return cards.size();
    }

    boolean needsReinsertion() {
        return awaitingReinsertion;
    }

    void requireCard() {
        if (cards.isEmpty()) {
            throw new GameActionException(EMPTY_PILE);
        }
    }

    void drawFor(Player player) {
        requireCard();
        String card = cards.remove(0);
        if (!KITTEN.equals(card)) {
            player.receive(card);
        } else if (player.getHand().contains(DEFUSE)) {
            awaitingReinsertion = true;
        } else {
            player.eliminate();
        }
    }

    void reinsertKitten(Player player, int position) {
        if (!awaitingReinsertion) {
            throw new GameActionException(NO_KITTEN);
        }
        if (position < 0 || position > cards.size()) {
            throw new IllegalArgumentException("Position outside draw pile");
        }
        player.spend(DEFUSE);
        cards.add(position, KITTEN);
        awaitingReinsertion = false;
    }

    void moveTopToBottom() {
        cards.add(cards.remove(0));
    }

    void shuffle(Random random) {
        Collections.shuffle(cards, random);
    }

    List<String> seeTheFuture() {
        return new ArrayList<>(topCards(FUTURE_DEPTH));
    }

    int soundcheck() {
        return Collections.frequency(topCards(SOUNDCHECK_DEPTH), KITTEN);
    }

    private List<String> topCards(int limit) {
        return cards.subList(0, Math.min(limit, cards.size()));
    }
}
