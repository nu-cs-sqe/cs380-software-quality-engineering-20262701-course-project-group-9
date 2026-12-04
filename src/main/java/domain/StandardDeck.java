package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StandardDeck {
    private StandardDeck() {
    }

    public static List<String> createCards() {
        List<String> cards = new ArrayList<>();
        for (String type : List.of("Exploding Kitten", "Attack", "Skip")) {
            cards.addAll(Collections.nCopies(3, type));
        }
        cards.addAll(Collections.nCopies(5, "Defuse"));
        for (String type : List.of("Shuffle", "Nope", "See the Future", "Tacocat", "Hairy Potato Cat",
                "Beard Cat", "Rainbow-Ralphing Cat")) {
            cards.addAll(Collections.nCopies(4, type));
        }
        return cards;
    }
}
