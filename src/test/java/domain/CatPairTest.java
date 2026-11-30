package domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CatPairTest {
    private static final class FixedIndexRandom extends Random {
        private static final long serialVersionUID = 1L;
        @Override
        public int nextInt(int bound) {
            assertEquals(3, bound);
            return 2;
        }
    }

    private Game game(
            List<String> firstHand,
            List<String> secondHand) {

        return new Game(
                List.of(
                        new Player(0, "Alice", firstHand),
                        new Player(1, "Bob", secondHand)
                ),
                List.of("Skip", "Favor"),
                0
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Tacocat",
            "Cattermelon",
            "Hairy Potato Cat",
            "Beard Cat",
            "Rainbow-Ralphing Cat"
    })
    void allFiveCatTypesCanFormPairs(String cat) {
        Game game = game(
                List.of(cat, cat),
                List.of("Attack")
        );

        assertEquals(
                List.of(cat),
                game.availableCatPairs()
        );

        String stolen = game.catPair(
                cat, 1, new Random(0)
        );

        assertEquals("Attack", stolen);

        assertEquals(
                List.of("Attack"),
                game.getPlayers().get(0).getHand()
        );

        assertTrue(
                game.getPlayers().get(1).getHand().isEmpty()
        );
    }

    @Test
    void noCatCardsIsRejected() {
        Game game = game(
                List.of("Skip"),
                List.of("Attack")
        );

        assertTrue(game.availableCatPairs().isEmpty());

        assertThrows(
                IllegalStateException.class,
                () -> game.catPair("Tacocat", 1)
        );

        assertEquals(
                List.of("Skip"),
                game.getCurrentPlayer().getHand()
        );
    }

    @Test
    void oneCatCardIsRejected() {
        Game game = game(
                List.of("Tacocat"),
                List.of("Attack")
        );

        assertThrows(
                IllegalStateException.class,
                () -> game.catPair("Tacocat", 1)
        );

        assertEquals(
                List.of("Tacocat"),
                game.getCurrentPlayer().getHand()
        );
    }

    @Test
    void differentCatsCannotFormPair() {
        Game game = game(
                List.of("Tacocat", "Cattermelon"),
                List.of("Attack")
        );

        assertTrue(game.availableCatPairs().isEmpty());

        assertThrows(
                IllegalStateException.class,
                () -> game.catPair("Tacocat", 1)
        );
    }

    @Test
    void threeCopiesConsumeExactlyTwo() {
        Game game = game(
                List.of(
                        "Tacocat",
                        "Tacocat",
                        "Tacocat"
                ),
                List.of("Attack")
        );

        game.catPair("Tacocat", 1);

        assertEquals(
                List.of("Tacocat", "Attack"),
                game.getCurrentPlayer().getHand()
        );
    }

    @Test
    void randomSelectionUsesChosenIndex() {
        Game game = game(
                List.of("Tacocat", "Tacocat"),
                List.of("Attack", "Skip", "Favor")
        );

        String stolen = game.catPair(
                "Tacocat", 1, new FixedIndexRandom()
        );

        assertEquals("Favor", stolen);

        assertEquals(
                List.of("Favor"),
                game.getPlayers().get(0).getHand()
        );

        assertEquals(
                List.of("Attack", "Skip"),
                game.getPlayers().get(1).getHand()
        );
    }

    @Test
    void emptyTargetHandIsRejected() {
        Game game = game(
                List.of("Tacocat", "Tacocat"),
                List.of()
        );

        assertTrue(game.catPairTargets().isEmpty());

        assertThrows(
                IllegalArgumentException.class,
                () -> game.catPair("Tacocat", 1)
        );

        assertEquals(
                List.of("Tacocat", "Tacocat"),
                game.getCurrentPlayer().getHand()
        );
    }

    @Test
    void selfTargetIsRejected() {
        Game game = game(
                List.of("Tacocat", "Tacocat"),
                List.of("Attack")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> game.catPair("Tacocat", 0)
        );

        assertEquals(
                2,
                Collections.frequency(
                        game.getCurrentPlayer().getHand(),
                        "Tacocat"
                )
        );
    }

    @Test
    void invalidTargetSeatsAreRejected() {
        Game game = game(
                List.of("Tacocat", "Tacocat"),
                List.of("Attack")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> game.catPair("Tacocat", -1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> game.catPair("Tacocat", 2)
        );
    }

    @Test
    void invalidCardTypeIsRejected() {
        Game game = game(
                List.of("Skip", "Skip"),
                List.of("Attack")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> game.catPair("Skip", 1)
        );

        assertEquals(
                List.of("Skip", "Skip"),
                game.getCurrentPlayer().getHand()
        );
    }

    @Test
    void nullRandomIsRejected() {
        Game game = game(
                List.of("Tacocat", "Tacocat"),
                List.of("Attack")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> game.catPair("Tacocat", 1, null)
        );

        assertEquals(
                List.of("Tacocat", "Tacocat"),
                game.getCurrentPlayer().getHand()
        );
    }

    @Test
    void pairDoesNotEndCurrentTurn() {
        Game game = game(
                List.of("Tacocat", "Tacocat"),
                List.of("Attack")
        );

        game.catPair("Tacocat", 1);

        assertEquals(
                0,
                game.getCurrentPlayer().getId()
        );

        assertEquals(1, game.getTurnsRemaining());
        assertEquals(2, game.getDrawPileSize());

        game.draw();

        assertEquals(
                List.of("Attack", "Skip"),
                game.getPlayers().get(0).getHand()
        );

        assertEquals(
                1,
                game.getCurrentPlayer().getId()
        );
    }

    @Test
    void cannotPlayDuringKittenReinsertion() {
        Game game = new Game(
                List.of(
                        new Player(
                                0,
                                "Alice",
                                List.of(
                                        "Tacocat",
                                        "Tacocat",
                                        "Defuse"
                                )
                        ),
                        new Player(
                                1,
                                "Bob",
                                List.of("Attack")
                        )
                ),
                List.of("Exploding Kitten", "Skip"),
                0
        );

        game.draw();

        assertTrue(game.needsReinsertion());

        assertThrows(
                IllegalStateException.class,
                () -> game.catPair("Tacocat", 1)
        );

        assertEquals(
                2,
                Collections.frequency(
                        game.getCurrentPlayer().getHand(),
                        "Tacocat"
                )
        );
    }

    @Test
    void cannotPlayAfterGameEnds() {
        Game game = new Game(
                List.of(
                        new Player(0, "Alice"),
                        new Player(
                                1,
                                "Bob",
                                List.of("Tacocat", "Tacocat")
                        )
                ),
                List.of("Exploding Kitten"),
                0
        );

        game.draw();

        assertTrue(game.getWinner().isPresent());

        assertThrows(
                IllegalStateException.class,
                () -> game.catPair("Tacocat", 0)
        );
    }

    @Test
    void pairPreservesAttackTurnDebt() {
        Game game = new Game(
                List.of(
                        new Player(
                                0,
                                "Alice",
                                List.of("Attack", "Favor")
                        ),
                        new Player(
                                1,
                                "Bob",
                                List.of("Tacocat", "Tacocat")
                        )
                ),
                List.of("Skip", "Favor"),
                0
        );

        // Alice plays Attack.
        game.attack();

        assertEquals(
                1,
                game.getCurrentPlayer().getId()
        );

        assertEquals(
                2,
                game.getTurnsRemaining()
        );

        // Bob plays Cat Pair and steals Alice's Favor.
        game.catPair("Tacocat", 0);

        // Cat Pair must not reduce the Attack turn debt.
        assertEquals(
                1,
                game.getCurrentPlayer().getId()
        );

        assertEquals(
                2,
                game.getTurnsRemaining()
        );

        // Bob receives the stolen card.
        assertEquals(
                List.of("Favor"),
                game.getPlayers().get(1).getHand()
        );

        // Alice has no cards remaining.
        assertTrue(
                game.getPlayers().get(0).getHand().isEmpty()
        );

        // Draw pile remains unchanged.
        assertEquals(2, game.getDrawPileSize());
    }
}
