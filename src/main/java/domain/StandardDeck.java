package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StandardDeck {
    private static final int KITTEN_ATTACK_AND_SKIP_COPIES = 3;
    private static final int DEFUSE_COPIES = 5;
    private static final int COPIES_PER_REMAINING_TYPE = 4;

    private StandardDeck() {
    }

    public static List<String> createCards() {
        List<String> cards = new ArrayList<>();
        for (String type : List.of("Exploding Kitten", "Attack", "Skip")) {
            cards.addAll(Collections.nCopies(KITTEN_ATTACK_AND_SKIP_COPIES, type));
        }
        cards.addAll(Collections.nCopies(DEFUSE_COPIES, "Defuse"));
        for (String type : List.of("Shuffle", "Nope", "See the Future", "Tacocat", "Hairy Potato Cat",
                "Beard Cat", "Rainbow-Ralphing Cat")) {
            cards.addAll(Collections.nCopies(COPIES_PER_REMAINING_TYPE, type));
        }
        return cards;
    }
}
