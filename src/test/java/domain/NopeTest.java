package domain;

import domain.Game.Action;
import domain.Game.PendingAction;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import static domain.GameActionException.Reason.*;
import static org.junit.jupiter.api.Assertions.*;

class NopeTest {
    private Game game(List<String> actor, List<String> opponent, String... deck) {
        return new Game(List.of(new Player(10, "A", actor), new Player(20, "B", opponent)), List.of(deck), 0);
    }

    private void rejected(GameActionException.Reason reason, Runnable move) {
        assertEquals(reason, assertThrows(GameActionException.class, move::run).getReason());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3})
    void resolvesByParityIncludingActorAndRepeatedResponses(int count) {
        Game game = game(List.of("Attack", "Nope"), List.of("Nope", "Nope"), "Skip");
        List<Integer> responses = List.of(1, 0, 1).subList(0, count);
        PendingAction pending = game.declareAction(Action.ATTACK);
        pending.validateResponses(responses);
        assertEquals(List.of("Attack", "Nope"), game.getCurrentPlayer().getHand());

        boolean canceled = count % 2 != 0;
        assertEquals(canceled, pending.isCanceledBy(responses));
        assertEquals(List.of("Attack", "Nope"), game.getCurrentPlayer().getHand());
        assertEquals(List.of("Nope", "Nope"), game.getPlayers().get(1).getHand());
        assertEquals(canceled, pending.resolve(responses).isCanceled());
        assertEquals(canceled ? 10 : 20, game.getCurrentPlayer().getId());
        assertEquals(canceled ? 1 : 2, game.getTurnsRemaining());
        assertEquals(count < 2 ? List.of("Nope") : List.of(), game.getPlayers().get(0).getHand());
        assertEquals(2 - (count + 1) / 2, game.getPlayers().get(1).getHand().size());
    }

    @Test
    void invalidResponseChainsAreAtomicAndCanBeRetried() {
        Game game = game(List.of("Skip"), List.of("Nope"), "Attack");
        PendingAction pending = game.declareAction(Action.SKIP);
        rejected(INVALID_ACTION, () -> pending.favorChoices(List.of()));
        rejected(NO_NOPE, () -> pending.resolve(List.of(1, 0)));
        rejected(NO_NOPE, () -> pending.resolve(List.of(1, 1)));
        rejected(INVALID_RESPONDER, () -> pending.resolve(List.of(1, -1)));
        rejected(INVALID_RESPONDER, () -> pending.resolve(List.of(1, 2)));
        rejected(INVALID_RESPONDER, () -> pending.resolve(Arrays.asList(1, null)));
        assertEquals(List.of("Skip"), game.getCurrentPlayer().getHand());
        assertEquals(List.of("Nope"), game.getPlayers().get(1).getHand());
        assertTrue(pending.resolve(List.of(1)).isCanceled());
        rejected(STALE_ACTION, () -> pending.resolve(List.of()));
        game.draw();
        rejected(STALE_ACTION, () -> pending.resolve(List.of()));
    }

    @Test
    void eliminatedPlayerCannotRespondEvenWithNope() {
        Game game = new Game(List.of(new Player(0, "A", List.of("Nope")),
                new Player(1, "B", List.of("Skip")), new Player(2, "C", List.of("Nope"))),
                List.of("Exploding Kitten"), 0);
        game.draw();
        PendingAction pending = game.declareAction(Action.SKIP);
        assertEquals(List.of(2), game.catPairTargets());
        rejected(INVALID_RESPONDER, () -> pending.resolve(List.of(2, 0)));
        assertEquals(List.of("Nope"), game.getPlayers().get(0).getHand());
        assertEquals(List.of("Nope"), game.getPlayers().get(2).getHand());
        assertEquals(List.of("Skip"), game.getCurrentPlayer().getHand());
    }

    @Test
    void rejectsInvalidDeclarationsBeforeResponses() {
        List<String> originalHand = List.of("Second Chance", "Favor", "Tacocat", "Cattermelon", "Nope");
        Game game = game(originalHand, List.of("Nope", "Gift"));
        rejected(INVALID_ACTION, () -> game.declareAction(Action.FAVOR));
        rejected(INVALID_ACTION, () -> game.declareAction(Action.CAT_PAIR));
        rejected(INVALID_ACTION, () -> game.declareCatPair(null, 1));
        rejected(NO_ATTACK, () -> game.declareAction(Action.ATTACK));
        rejected(EMPTY_PILE, () -> game.declareAction(Action.SECOND));
        rejected(NEED_PAIR, () -> game.declareCatPair("Tacocat", 1));
        rejected(INVALID_TARGET, () -> game.declareFavor(0));
        rejected(INVALID_CARD, () -> game.declareFavor(1).resolve(List.of(0, 1), 1));
        rejected(INVALID_CARD, () -> game.declareFavor(1).resolve(List.of(), -1));
        assertEquals(originalHand, game.getCurrentPlayer().getHand());
        assertEquals(List.of("Nope", "Gift"), game.getPlayers().get(1).getHand());
    }

    @ParameterizedTest
    @EnumSource(value = Action.class, names = {"ATTACK", "SKIP"})
    void cancellationPreservesAttackDebtAndCurrentPlayer(Action action) {
        Game game = game(List.of("Attack", "Nope"), List.of("Attack", "Skip"), "Gift");
        game.attack();
        assertTrue(game.declareAction(action).resolve(List.of(0)).isCanceled());
        assertEquals(20, game.getCurrentPlayer().getId());
        assertEquals(2, game.getTurnsRemaining());
        game.draw();
        assertEquals(20, game.getCurrentPlayer().getId());
        assertEquals(1, game.getTurnsRemaining());
    }

    @ParameterizedTest
    @EnumSource(value = Action.class, names = {"SHUFFLE", "SECOND", "FUTURE", "SOUNDCHECK"})
    void cancellationLeavesThePileAndSuppressesReveals(Action action) {
        Game game = game(List.of("Shuffle", "Second Chance", "See the Future", "See the Future", "Soundcheck"),
                List.of("Nope"), "First", "Exploding Kitten", "Third", "Fourth");
        Game.ActionResult result = game.declareAction(action).resolve(List.of(1));
        assertTrue(result.isCanceled());
        assertTrue(result.getFutureCards().isEmpty());
        assertEquals(0, result.getKittenCount());
        assertEquals(4, game.getDrawPileSize());
        assertEquals(List.of("First", "Exploding Kitten"), game.seeTheFuture());
        assertEquals(10, game.getCurrentPlayer().getId());
    }

    @Test
    void canceledFavorDoesNotTransfer() {
        Game game = game(List.of("Favor"), List.of("Nope", "Gift"), "Skip");
        PendingAction pending = game.declareFavor(1);
        rejected(INVALID_ACTION, () -> pending.favorChoices(List.of(1)));
        assertTrue(pending.resolve(List.of(1)).isCanceled());
        assertEquals(List.of(), game.getCurrentPlayer().getHand());
        assertEquals(List.of("Gift"), game.getPlayers().get(1).getHand());
    }

    @Test
    void canceledPairSpendsExactlyTwoMatchingCardsAndDoesNotSteal() {
        Game game = game(List.of("Tacocat", "Cattermelon", "Tacocat", "Tacocat"),
                List.of("Nope", "Gift"), "Skip");
        Game.ActionResult result = game.declareCatPair("Tacocat", 1).resolve(List.of(1));
        assertTrue(result.isCanceled());
        assertTrue(result.getStolenCard().isEmpty());
        assertEquals(List.of("Cattermelon", "Tacocat"), game.getCurrentPlayer().getHand());
        assertEquals(List.of("Gift"), game.getPlayers().get(1).getHand());
    }

    @Test
    void favorSelectsFromRemainingCardsAfterTwoResponses() {
        Game game = game(List.of("Favor", "Nope"), List.of("Nope", "Gift", "Second Gift"), "Skip");
        PendingAction pending = game.declareFavor(1);
        assertEquals(List.of("Nope", "Gift", "Second Gift"), pending.favorChoices(List.of()));
        assertEquals(List.of("Gift", "Second Gift"), pending.favorChoices(List.of(1, 0)));
        assertFalse(pending.resolve(List.of(1, 0), 1).isCanceled());
        assertEquals(List.of("Second Gift"), game.getCurrentPlayer().getHand());
        assertEquals(List.of("Gift"), game.getPlayers().get(1).getHand());
    }

    @Test
    void aTargetCanSpendTheirEntireHandOnResponses() {
        Game game = game(List.of("Favor", "Nope"), List.of("Nope"), "Skip");
        PendingAction pending = game.declareFavor(1);
        assertTrue(pending.favorChoices(List.of(1, 0)).isEmpty());
        rejected(INVALID_CARD, () -> pending.resolve(List.of(1, 0), 0));
        assertFalse(pending.resolve(List.of(1, 0)).isCanceled());
        assertTrue(game.getPlayers().stream().allMatch(player -> player.getHand().isEmpty()));
    }

    @Test
    void catPairCanOnlyStealCardsLeftAfterResponses() {
        Game game = game(List.of("Tacocat", "Tacocat", "Nope"), List.of("Nope", "Gift"), "Skip");
        Game.ActionResult result = game.declareCatPair("Tacocat", 1).resolve(List.of(1, 0));
        assertFalse(result.isCanceled());
        assertEquals("Gift", result.getStolenCard().orElseThrow());
        assertEquals(List.of("Gift"), game.getCurrentPlayer().getHand());
        assertTrue(game.getPlayers().get(1).getHand().isEmpty());
    }

    @Test
    void aNormalActionInvalidatesAnEarlierDeclaration() {
        Game game = game(List.of("Skip", "Second Chance"), List.of("Nope"), "Gift");
        PendingAction pending = game.declareAction(Action.SKIP);
        game.secondChance();
        rejected(STALE_ACTION, () -> pending.resolve(List.of(1)));
        assertEquals(List.of("Skip"), game.getCurrentPlayer().getHand());
        assertEquals(List.of("Nope"), game.getPlayers().get(1).getHand());
    }

    @ParameterizedTest
    @CsvSource({"ATTACK,Attack", "SKIP,Skip", "SHUFFLE,Shuffle", "FUTURE,See the Future",
            "SECOND,Second Chance", "SOUNDCHECK,Soundcheck"})
    void playingACardThenDrawingCannotReviveAnOldSkip(Action action, String card) {
        Game game = game(List.of("Skip", card), List.of("Skip"), "Gift");
        PendingAction oldSkip = game.declareAction(Action.SKIP);
        game.declareAction(action).resolve(List.of());
        game.draw();

        Player active = game.getCurrentPlayer();
        rejected(STALE_ACTION, () -> oldSkip.resolve(List.of()));
        assertEquals(active.getId(), game.getCurrentPlayer().getId());
        assertEquals(active.getHand(), game.getCurrentPlayer().getHand());
    }

    @Test
    void oldFavorCannotShowTheDonorsHandAfterTwoTransfers() {
        Game game = game(List.of("Favor", "Tacocat", "Tacocat"), List.of("First", "Second"), "Skip");
        PendingAction oldFavor = game.declareFavor(1);
        game.favor(1, 0);
        game.catPair("Tacocat", 1);

        rejected(STALE_ACTION, () -> oldFavor.favorChoices(List.of()));
        assertEquals(List.of("First", "Second"), game.getCurrentPlayer().getHand());
    }

    @Test
    void drawKittenAndDefuseNeverOpenAResponseWindow() {
        Game game = game(List.of("Defuse", "Nope", "Skip"), List.of("Nope"), "Exploding Kitten");
        PendingAction oldSkip = game.declareAction(Action.SKIP);
        rejected(INVALID_ACTION, () -> game.declareAction(null));
        for (String card : List.of("Draw", "Exploding Kitten", "Defuse", "Nope")) {
            rejected(INVALID_ACTION, () -> game.declareCatPair(card, 1));
        }
        game.draw();
        assertTrue(game.needsReinsertion());
        game.reinsertKitten(0);
        rejected(STALE_ACTION, () -> oldSkip.resolve(List.of()));
        assertEquals(List.of("Nope", "Skip"), game.getPlayers().get(0).getHand());
        game.draw();
        assertTrue(game.getWinner().isPresent());
        assertEquals(List.of("Nope"), game.getPlayers().get(1).getHand());
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void declarationAndResolutionAreBlockedDuringReinsertionOrGameOver(boolean defuse) {
        Game game = game(defuse ? List.of("Skip", "Defuse") : List.of("Skip"),
                List.of("Nope"), "Exploding Kitten");
        PendingAction pending = game.declareAction(Action.SKIP);
        game.draw();
        rejected(ACTION_BLOCKED, () -> game.declareAction(Action.SKIP));
        rejected(ACTION_BLOCKED, () -> pending.resolve(List.of(1)));
        assertEquals(List.of("Nope"), game.getPlayers().get(1).getHand());
        assertTrue(game.getPlayers().get(0).getHand().contains("Skip"));
    }

    @Test
    void repeatedDonorResponsesPreserveTheProjectedFavorOrderOnRetry() {
        List<String> actor = List.of("Favor", "Nope", "Nope");
        List<String> donor = List.of("Nope", "First", "Nope", "Last");
        Game game = game(actor, donor, "Skip");
        PendingAction favor = game.declareFavor(1);
        List<Integer> responses = List.of(1, 0, 1, 0);

        assertEquals(List.of("First", "Last"), favor.favorChoices(responses));
        rejected(INVALID_CARD, () -> favor.resolve(responses, 2));
        assertEquals(actor, game.getCurrentPlayer().getHand());
        assertEquals(donor, game.getPlayers().get(1).getHand());

        favor.resolve(responses, 1);
        assertEquals(List.of("Last"), game.getCurrentPlayer().getHand());
        assertEquals(List.of("First"), game.getPlayers().get(1).getHand());
    }
}
