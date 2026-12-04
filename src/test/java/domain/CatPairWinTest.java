package domain;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class CatPairWinTest {
    private static final String CAT = "Tacocat";
    private static final String BEARD = "Beard Cat";

    private Game game(List<String> actor, List<String> target) {
        return new Game(List.of(new Player(0, "Ana", actor), new Player(1, "Bo", target)),
                List.of("Skip", "Skip", "Skip"), 0);
    }

    @Test
    void samePlayerMayWinOnOneTurnAndNoFurtherActionIsAllowed() {
        Game game = game(List.of(CAT, CAT, CAT, CAT), List.of("Attack", "Attack"));
        assertTrue(game.getWinner().isEmpty());
        assertEquals("Attack", game.catPair(CAT, 1));
        assertTrue(game.getWinner().isEmpty());
        assertEquals("Attack", game.catPair(CAT, 1));
        assertEquals("Ana", game.getWinner().orElseThrow().getName());
        assertEquals(List.of("Attack", "Attack"), game.getCurrentPlayer().getHand());
        assertTrue(game.getPlayers().stream().allMatch(Player::isAlive));
        assertEquals(GameActionException.Reason.ACTION_BLOCKED,
                assertThrows(GameActionException.class, game::draw).getReason());
        assertEquals(3, game.getDrawPileSize());
    }

    @Test
    void separatePlayersKeepTheirOwnStealsAcrossTurns() {
        Game game = new Game(List.of(new Player(0, "Ana", List.of(CAT, CAT)),
                new Player(1, "Bo", List.of(CAT, CAT, BEARD, BEARD)),
                new Player(2, "Cy", List.of("Skip", "Skip", "Skip"))),
                List.of("Skip", "Skip", "Skip", "Skip"), 0);
        game.catPair(CAT, 2);
        game.draw();
        game.catPair(CAT, 2);
        assertTrue(game.getWinner().isEmpty());
        game.draw();
        game.draw();
        game.draw();
        game.declareCatPair(BEARD, 2).resolve(List.of());
        assertEquals("Bo", game.getWinner().orElseThrow().getName());
    }

    @Test
    void canceledPairDoesNotAdvanceOrEraseEarlierCredit() {
        Game game = game(List.of(CAT, CAT, CAT, CAT, BEARD, BEARD, "Nope"),
                List.of("Skip", "Skip"));
        game.catPair(CAT, 1);
        game.declareCatPair(CAT, 1).resolve(List.of(0));
        assertTrue(game.getWinner().isEmpty());
        assertEquals(List.of("Skip"), game.getPlayers().get(1).getHand());
        game.declareCatPair(BEARD, 1).resolve(List.of());
        assertEquals("Ana", game.getWinner().orElseThrow().getName());
    }

    @Test
    void counterNopeCountsTheActualTransferOnlyOnce() {
        Game game = game(List.of(CAT, CAT, BEARD, BEARD, "Nope"), List.of("Nope", "Skip", "Skip"));
        assertEquals("Skip", game.declareCatPair(CAT, 1).resolve(List.of(1, 0)).getStolenCard().orElseThrow());
        assertTrue(game.getWinner().isEmpty());
        game.declareCatPair(BEARD, 1).resolve(List.of());
        assertEquals("Ana", game.getWinner().orElseThrow().getName());
    }

    @Test
    void restoredPairAgainstAnEmptyHandEarnsNoSteal() {
        Game game = new Game(List.of(new Player(0, "Ana", List.of(CAT, CAT, BEARD, BEARD, "Nope")),
                new Player(1, "Bo", List.of("Nope")), new Player(2, "Cy", List.of("Skip"))), List.of(), 0);
        game.catPair(BEARD, 2);
        assertTrue(game.declareCatPair(CAT, 1).resolve(List.of(1, 0)).getStolenCard().isEmpty());
        assertTrue(game.getWinner().isEmpty());
    }

    @Test
    void invalidPairsAndFavorDoNotCount() {
        Game game = game(List.of(CAT, CAT, "Favor"), List.of("Attack", "Attack"));
        assertThrows(IllegalArgumentException.class, () -> game.catPair(CAT, 0));
        game.favor(1, 0);
        game.catPair(CAT, 1);
        assertTrue(game.getWinner().isEmpty());
    }

    @Test
    void winningBlocksCatPairChoicesAndAReplayOfTheWinningAction() {
        Game game = game(List.of(CAT, CAT, BEARD, BEARD), List.of("Skip", "Skip"));
        game.catPair(CAT, 1);
        Game.PendingAction winningPair = game.declareCatPair(BEARD, 1);
        winningPair.resolve(List.of());
        assertEquals(GameActionException.Reason.ACTION_BLOCKED,
                assertThrows(GameActionException.class, game::availableCatPairs).getReason());
        assertEquals(GameActionException.Reason.ACTION_BLOCKED,
                assertThrows(GameActionException.class, game::catPairTargets).getReason());
        assertEquals(GameActionException.Reason.ACTION_BLOCKED,
                assertThrows(GameActionException.class, () -> game.catPair(CAT, 1)).getReason());
        assertEquals(GameActionException.Reason.ACTION_BLOCKED,
                assertThrows(GameActionException.class, () -> winningPair.resolve(List.of())).getReason());
    }

    @Test
    void newGameWithTheSamePlayersStartsWithZeroSteals() {
        List<Player> players = List.of(new Player(0, "Ana", List.of(CAT, CAT, CAT, CAT)),
                new Player(1, "Bo", List.of("Skip", "Skip")));
        for (int round = 0; round < 2; round++) {
            Game game = new Game(players, List.of(), 0);
            game.catPair(CAT, 1);
            assertTrue(game.getWinner().isEmpty());
            game.catPair(CAT, 1);
            assertEquals("Ana", game.getWinner().orElseThrow().getName());
        }
    }

    @Test
    void eliminationCanStillAwardTheWinToTheOtherPlayer() {
        Game game = new Game(List.of(new Player(0, "Ana", List.of(CAT, CAT)),
                new Player(1, "Bo", List.of("Skip"))), List.of("Exploding Kitten"), 0);
        game.catPair(CAT, 1);
        game.draw();
        assertEquals("Bo", game.getWinner().orElseThrow().getName());
    }
}
