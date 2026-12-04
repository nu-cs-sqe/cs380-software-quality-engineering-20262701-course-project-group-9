package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public final class CardDistribution {
    private static final String DEFUSE_CARD = "Defuse";
    private static final String EXPLODING_KITTEN_CARD = "Exploding Kitten";
    private static final int RANDOM_CARDS_PER_PLAYER = 5;

    private final List<List<String>> hands;
    private final List<String> drawPile;

    public CardDistribution(int playerCount, List<String> deck) {
        this(playerCount, deck, ThreadLocalRandom.current());
    }

    CardDistribution(int playerCount, List<String> deck, Random random) {
        new PlayerSetup(playerCount);
        List<String> pool = new DeckSetup(deck).getCards();
        int kittensNeeded = playerCount - 1;
        if (Collections.frequency(pool, EXPLODING_KITTEN_CARD) < kittensNeeded) {
            throw new IllegalArgumentException("Too few Exploding Kittens for the initial deal");
        }
        pool.removeIf(EXPLODING_KITTEN_CARD::equals);
        for (int seat = 0; seat < playerCount; seat++) {
            if (!pool.remove(DEFUSE_CARD)) {
                throw new IllegalArgumentException("Each player needs a starting Defuse");
            }
        }
        if (pool.size() < playerCount * RANDOM_CARDS_PER_PLAYER) {
            throw new IllegalArgumentException("Too few cards for the initial deal");
        }
        Collections.shuffle(pool, random);
        hands = dealHands(playerCount, pool);
        drawPile = pool;
        drawPile.addAll(Collections.nCopies(kittensNeeded, EXPLODING_KITTEN_CARD));
        Collections.shuffle(drawPile, random);
    }

    private List<List<String>> dealHands(int playerCount, List<String> pool) {
        List<List<String>> dealt = new ArrayList<>();
        for (int seat = 0; seat < playerCount; seat++) {
            List<String> hand = new ArrayList<>();
            hand.add(DEFUSE_CARD);
            for (int card = 0; card < RANDOM_CARDS_PER_PLAYER; card++) {
                hand.add(pool.remove(0));
            }
            dealt.add(hand);
        }
        return dealt;
    }

    public List<List<String>> getHands() {
        List<List<String>> handCopies = new ArrayList<>();
        for (List<String> hand : hands) {
            handCopies.add(new ArrayList<>(hand));
        }
        return handCopies;
    }

    public List<String> getDrawPile() {
        return new ArrayList<>(drawPile);
    }
}
