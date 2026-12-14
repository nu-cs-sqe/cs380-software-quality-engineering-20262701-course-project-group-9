
package domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class AttackTest {

    private Game game(List<String> aHand, List<String> bHand,
            List<String> deck) {
        return new Game(
                List.of(
                        new Player(0, "A", aHand),
                        new Player(1, "B", bHand)
                ),
                deck,
                0
        );
    }

    @Test
    void attackGivesNextPlayerTwoTurns() {
        Game game = game(
                List.of("Attack"),
                List.of(),
                List.of("Skip", "Favor")
        );

        game.attack();

        assertEquals(1, game.getCurrentPlayer().getId());
        assertEquals(2, game.getTurnsRemaining());
        assertTrue(game.getPlayers().get(0).getHand().isEmpty());
        assertEquals(2, game.getDrawPileSize());
    }

    @Test
    void firstDrawKeepsAttackedPlayerActive() {
        Game game = game(
                List.of("Attack"),
                List.of(),
                List.of("Skip", "Favor")
        );

        game.attack();
        game.draw();

        assertEquals(1, game.getCurrentPlayer().getId());
        assertEquals(1, game.getTurnsRemaining());
        assertEquals(
                List.of("Skip"),
                game.getPlayers().get(1).getHand()
        );
    }

    @Test
    void secondDrawCompletesAttack() {
        Game game = game(
                List.of("Attack"),
                List.of(),
                List.of("Skip", "Favor")
        );

        game.attack();
        game.draw();
        game.draw();

        assertEquals(0, game.getCurrentPlayer().getId());
        assertEquals(1, game.getTurnsRemaining());
        assertEquals(
                List.of("Skip", "Favor"),
                game.getPlayers().get(1).getHand()
        );
    }

    @Test
    void skipConsumesOnlyOneRequiredTurn() {
        Game game = game(
                List.of("Attack"),
                List.of("Skip"),
                List.of("Favor")
        );

        game.attack();
        game.skip();

        assertEquals(1, game.getCurrentPlayer().getId());
        assertEquals(1, game.getTurnsRemaining());
        assertTrue(game.getPlayers().get(1).getHand().isEmpty());

        game.draw();

        assertEquals(0, game.getCurrentPlayer().getId());
    }

    @Test
    void attacksCanStack() {
        Game game = game(
                List.of("Attack"),
                List.of("Attack"),
                List.of("Skip", "Favor", "Shuffle", "Nope")
        );

        game.attack();

        assertEquals(2, game.getTurnsRemaining());

        game.attack();

        assertEquals(0, game.getCurrentPlayer().getId());
        assertEquals(4, game.getTurnsRemaining());
        assertTrue(game.getPlayers().get(1).getHand().isEmpty());
    }

    @Test
    void missingAttackDoesNotChangeTurn() {
        Game game = game(
                List.of("Skip"),
                List.of(),
                List.of("Favor")
        );

        assertThrows(
                IllegalStateException.class,
                game::attack
        );

        assertEquals(0, game.getCurrentPlayer().getId());
        assertEquals(1, game.getTurnsRemaining());
        assertEquals(
                List.of("Skip"),
                game.getPlayers().get(0).getHand()
        );
    }

    @Test
    void eliminationCancelsRemainingAttackTurns() {
        Game game = new Game(
                List.of(
                        new Player(0, "A", List.of("Attack")),
                        new Player(1, "B"),
                        new Player(2, "C")
                ),
                List.of("Exploding Kitten", "Skip"),
                0
        );

        game.attack();
        game.draw();

        assertFalse(game.getPlayers().get(1).isAlive());
        assertEquals(2, game.getCurrentPlayer().getId());
        assertEquals(1, game.getTurnsRemaining());
    }

    @Test
    void defuseCompletesOnlyOneAttackTurn() {
        Game game = game(
                List.of("Attack"),
                List.of("Defuse"),
                List.of("Exploding Kitten", "Skip")
        );

        game.attack();
        game.draw();

        assertTrue(game.needsReinsertion());
        assertEquals(2, game.getTurnsRemaining());

        game.reinsertKitten(1);

        assertFalse(game.needsReinsertion());
        assertEquals(1, game.getCurrentPlayer().getId());
        assertEquals(1, game.getTurnsRemaining());
    }

    @Test
    void attackMustWaitForKittenReinsertion() {
        List<String> hand = List.of("Defuse", "Attack");
        Game game = game(hand, List.of(), List.of("Exploding Kitten", "Skip"));
        game.draw();

        GameActionException error = assertThrows(GameActionException.class, game::attack);
        assertEquals(GameActionException.Reason.ACTION_BLOCKED, error.getReason());
        assertEquals(0, game.getCurrentPlayer().getId());
        assertEquals(hand, game.getCurrentPlayer().getHand());
        assertEquals(1, game.getTurnsRemaining());
        assertTrue(game.needsReinsertion());

        game.reinsertKitten(1);
        assertEquals(List.of("Attack"), game.getPlayers().get(0).getHand());
        assertEquals(1, game.getCurrentPlayer().getId());
    }

    @Test
    void cannotAttackAfterGameEnds() {
        Game game = game(
                List.of("Attack"),
                List.of(),
                List.of("Exploding Kitten")
        );

        game.draw();

        assertTrue(game.getWinner().isPresent());

        assertThrows(
                IllegalStateException.class,
                game::attack
        );
    }

    @Test
    void playingOneOfTwoAttacksLeavesTheOtherInHand() {
        Game game = game(List.of("Attack", "Attack"), List.of(), List.of("Skip"));

        game.attack();

        assertEquals(List.of("Attack"), game.getPlayers().get(0).getHand());
        assertEquals(1, game.getCurrentPlayer().getId());
        assertEquals(2, game.getTurnsRemaining());
    }

    @Test
    void attackingOnTheLastOwedTurnTransfersThreeTurns() {
        Game game = game(List.of("Attack"), List.of("Skip", "Attack"), List.of("Favor"));
        game.attack();
        game.skip();
        assertEquals(1, game.getTurnsRemaining());

        game.attack();

        assertEquals(0, game.getCurrentPlayer().getId());
        assertEquals(3, game.getTurnsRemaining());
        assertEquals(1, game.getDrawPileSize());
    }
}
