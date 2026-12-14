package ui;

import domain.Game;
import domain.Game.Action;
import domain.Game.ActionResult;
import domain.Game.PendingAction;
import domain.GameActionException;
import domain.GameSetup;
import domain.Player;
import domain.PlayerSetup;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import ui.ConsolePrompts.Response;

final class ConsoleGame {
    private final ConsolePrompts prompts;

    ConsoleGame(BufferedReader input, PrintStream output) {
        prompts = new ConsolePrompts(input, output);
    }

    boolean chooseLanguage() throws IOException {
        return prompts.chooseLanguage();
    }

    void start() throws IOException {
        if (!chooseLanguage()) {
            return;
        }
        Integer count = prompts.readNumber("setup.count", PlayerSetup.MIN_PLAYERS, PlayerSetup.MAX_PLAYERS);
        if (count == null) {
            return;
        }
        List<String> names = new ArrayList<>();
        for (int seat = 1; seat <= count; seat++) {
            String name = prompts.readName(seat);
            if (name == null) {
                return;
            }
            names.add(name);
        }
        Integer first = prompts.readNumber("setup.first", 1, count);
        if (first != null) {
            play(new Game(new GameSetup(count, names, first - 1)));
        }
    }

    void play(Game game) throws IOException {
        while (game.getWinner().isEmpty()) {
            if (game.needsReinsertion()) {
                Integer position = prompts.readPrivatePosition(game.getDrawPileSize());
                if (position == null) {
                    return;
                }
                game.reinsertKitten(position);
                continue;
            }
            Player player = game.getCurrentPlayer();
            String command = prompts.readTurnAction(game, player);
            if (command == null) {
                return;
            }
            takeAction(game, player, command);
        }
        prompts.say(game.wonByCatPair() ? "win.pair" : "win", game.getWinner().orElseThrow().getName());
    }

    private void takeAction(Game game, Player player, String command) throws IOException {
        try {
            switch (command) {
                case "skip":
                case "future":
                case "shuffle":
                case "soundcheck":
                case "second":
                case "attack":
                    playAction(game, player, Action.valueOf(command.toUpperCase(Locale.ROOT)));
                    break;
                case "favor":
                    playFavor(game, player);
                    break;
                case "pair":
                    playCatPair(game, player);
                    break;
                case "draw":
                    game.draw();
                    showDrawResult(game, player);
                    break;
                default:
                    prompts.say("command.unknown");
            }
        } catch (GameActionException invalidMove) {
            prompts.say("error." + invalidMove.getReason().name());
        }
    }

    private void announceCard(Player actor, String card) {
        prompts.say("played", actor.getName(), prompts.card(card));
    }

    private void playAction(Game game, Player actor, Action action) throws IOException {
        PendingAction pending = game.declareAction(action);
        List<Integer> responses = uncanceledResponses(game, actor, pending);
        if (responses == null) {
            return;
        }
        if (action == Action.FUTURE && !prompts.returnToActor(actor)) {
            return;
        }
        ActionResult result = pending.resolve(responses);
        if (action == Action.FUTURE) {
            prompts.showFuture(result.getFutureCards());
        } else if (action == Action.SOUNDCHECK) {
            prompts.say("soundcheck", actor.getName(), result.getKittenCount());
        } else {
            announceCard(actor, pending.getCard());
        }
    }

    private void playCatPair(Game game, Player actor) throws IOException {
        List<Integer> targets = game.catPairTargets();
        String cat = choosePlayablePair(game.availableCatPairs(), targets);
        if (cat == null) {
            return;
        }
        prompts.say("opponents");
        List<Player> players = game.getPlayers();
        Integer seat = prompts.chooseOpponent(players, targets);
        if (seat != null) {
            PendingAction pair = game.declareCatPair(cat, seat);
            resolvePair(game, actor, pair, players.get(seat));
        }
    }

    private String choosePlayablePair(List<String> pairs, List<Integer> targets) throws IOException {
        if (pairs.isEmpty()) {
            prompts.say("error.NEED_PAIR");
            return null;
        }
        if (targets.isEmpty()) {
            prompts.say("pair.noTarget");
            return null;
        }
        return prompts.choosePair(pairs);
    }

    private void resolvePair(Game game, Player actor, PendingAction pair, Player target) throws IOException {
        List<Integer> responses = uncanceledResponses(game, actor, pair);
        if (responses == null) {
            return;
        }
        ActionResult result = pair.resolve(responses);
        prompts.say("pair.played", actor.getName(), prompts.card(pair.getCard()));
        if (result.getStolenCard().isEmpty()) {
            prompts.say("pair.noTarget");
            return;
        }
        prompts.say("pair.taken", target.getName());
        prompts.revealStolenCard(actor, result.getStolenCard().orElseThrow());
    }

    private void playFavor(Game game, Player actor) throws IOException {
        List<Integer> targets = game.favorTargets();
        if (targets.isEmpty()) {
            prompts.say("favor.noTarget");
            return;
        }
        List<Player> players = game.getPlayers();
        Integer seat = prompts.chooseOpponent(players, targets);
        if (seat == null) {
            return;
        }
        PendingAction favor = game.declareFavor(seat);
        List<Integer> responses = uncanceledResponses(game, actor, favor);
        if (responses != null && prompts.handOffToDonor(players.get(seat), seat)) {
            resolveFavor(favor, responses, actor);
        }
    }

    private void resolveFavor(PendingAction favor, List<Integer> responses, Player actor) throws IOException {
        List<String> hand = favor.favorChoices(responses);
        if (hand.isEmpty()) {
            favor.resolve(responses);
            prompts.say("favor.noTarget");
        } else {
            Integer card = prompts.chooseGift(hand);
            if (card == null) {
                return;
            }
            favor.resolve(responses, card - 1);
        }
        prompts.say("favor.back", actor.getName());
    }

    private List<Integer> uncanceledResponses(Game game, Player actor, PendingAction pending) throws IOException {
        prompts.clearScreen();
        prompts.say("nope.declared", actor.getName(), prompts.card(pending.getCard()));
        List<Integer> responses = readResponses(game.getPlayers(), pending);
        if (responses != null && pending.isCanceledBy(responses)) {
            pending.resolve(responses);
            prompts.say("nope.canceled", prompts.card(pending.getCard()));
            return null;
        }
        return responses;
    }

    private List<Integer> livingSeats(List<Player> players) {
        List<Integer> seats = new ArrayList<>();
        for (int seat = 0; seat < players.size(); seat++) {
            if (players.get(seat).isAlive()) {
                seats.add(seat);
            }
        }
        return seats;
    }

    private List<Integer> readResponses(List<Player> players, PendingAction pending) throws IOException {
        List<Integer> living = livingSeats(players);
        List<Integer> responses = new ArrayList<>();
        int passes = 0;
        int next = 0;
        while (passes < living.size()) {
            int seat = living.get(next);
            String responder = prompts.seatLabel(players.get(seat), seat);
            Response response = readValidResponse(pending, responses, seat, responder);
            if (response == null) {
                return null;
            }
            passes = response == Response.NOPE ? 0 : passes + 1;
            next = (next + 1) % living.size();
        }
        return responses;
    }

    private Response readValidResponse(PendingAction pending, List<Integer> responses,
                                       int seat, String responder) throws IOException {
        while (true) {
            Response response = prompts.readResponse(responder);
            if (response != Response.NOPE) {
                return response;
            }
            if (stageNope(pending, responses, seat)) {
                prompts.say("nope.staged", responder, prompts.card("Nope"));
                return Response.NOPE;
            }
        }
    }

    private boolean stageNope(PendingAction pending, List<Integer> responses, int seat) {
        responses.add(seat);
        try {
            pending.validateResponses(responses);
            return true;
        } catch (GameActionException rejected) {
            responses.remove(responses.size() - 1);
            prompts.say("error." + rejected.getReason().name());
            return false;
        }
    }

    private void showDrawResult(Game game, Player player) {
        if (game.needsReinsertion()) {
            prompts.say("draw.defuse", player.getName());
            return;
        }
        boolean eliminated = game.getPlayers().stream()
                .anyMatch(p -> p.getId() == player.getId() && !p.isAlive());
        prompts.say(eliminated ? "draw.eliminated" : "draw.card", player.getName());
    }
}
