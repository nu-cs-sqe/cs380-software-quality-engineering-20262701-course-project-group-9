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
import java.util.stream.Collectors;

final class ConsoleGame {
    private final BufferedReader input;
    private final PrintStream output;
    private Messages messages = new Messages(Locale.ENGLISH);

    ConsoleGame(BufferedReader input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    private void say(String key, Object... arguments) {
        output.println(messages.text(key, arguments));
    }

    private String inAllLanguages(List<Messages> choices, String key) {
        return choices.stream().map(choice -> choice.text(key)).collect(Collectors.joining(" / "));
    }

    boolean chooseLanguage() throws IOException {
        List<Messages> choices = Messages.available();
        while (true) {
            output.println(inAllLanguages(choices, "language.choose"));
            for (int i = 0; i < choices.size(); i++) {
                Messages choice = choices.get(i);
                output.println((i + 1) + ". " + choice.text("language.name") + " [" + choice.tag() + "]");
            }
            output.println(inAllLanguages(choices, "language.default"));
            String line = input.readLine();
            if (line == null) {
                return false;
            }
            String token = line.isBlank() ? Locale.ENGLISH.toLanguageTag() : line.strip();
            for (int i = 0; i < choices.size(); i++) {
                Messages choice = choices.get(i);
                if (choice.tag().equalsIgnoreCase(token) || Integer.toString(i + 1).equals(token)) {
                    messages = choice;
                    return true;
                }
            }
            output.println(inAllLanguages(choices, "language.retry"));
        }
    }

    void start() throws IOException {
        if (!chooseLanguage()) {
            return;
        }
        Integer count = readNumber("setup.count", PlayerSetup.MIN_PLAYERS, PlayerSetup.MAX_PLAYERS);
        if (count == null) {
            return;
        }
        List<String> names = new ArrayList<>();
        for (int seat = 1; seat <= count; seat++) {
            say("setup.name", seat);
            String name = input.readLine();
            if (name == null) {
                return;
            }
            names.add(name.trim().isEmpty() ? messages.text("setup.default", seat) : name);
        }
        Integer first = readNumber("setup.first", 1, count);
        if (first != null) {
            play(new Game(new GameSetup(count, names, first - 1)));
        }
    }

    void play(Game game) throws IOException {
        while (game.getWinner().isEmpty()) {
            if (game.needsReinsertion()) {
                Integer position = readPrivatePosition(game.getDrawPileSize());
                if (position == null) {
                    return;
                }
                game.reinsertKitten(position);
                continue;
            }
            Player player = game.getCurrentPlayer();
            String command = readTurnAction(game, player);
            if (command == null) {
                return;
            }
            takeAction(game, player, command);
        }
        say(game.wonByCatPair() ? "win.pair" : "win", game.getWinner().orElseThrow().getName());
    }

    private String readTurnAction(Game game, Player player) throws IOException {
        String command = readCommand(game, player);
        while ("hand".equals(command)) {
            openPrivateScreen();
            try {
                say("hand", messages.cards(player.getHand()));
                command = readCommand(game, player);
            } finally {
                restorePublicScreen();
            }
        }
        return command;
    }

    private String readCommand(Game game, Player player) throws IOException {
        say("turn", player.getName(), messages.menu(), game.getTurnsRemaining());
        String line = input.readLine();
        return line == null ? null : messages.command(line);
    }

    private Integer readPrivatePosition(int pileSize) throws IOException {
        openPrivateScreen();
        try {
            return readNumber("reinsert", 0, pileSize);
        } finally {
            restorePublicScreen();
        }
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
                    say("command.unknown");
            }
        } catch (GameActionException invalidMove) {
            say("error." + invalidMove.getReason().name());
        }
    }

    private void announceCard(Player actor, String card) {
        say("played", actor.getName(), messages.card(card));
    }

    private void playAction(Game game, Player actor, Action action) throws IOException {
        PendingAction pending = game.declareAction(action);
        List<Integer> responses = readResponses(game, actor, pending);
        if (responses == null || resolveCancellation(pending, responses)) {
            return;
        }
        if (action == Action.FUTURE && !returnToActor(actor)) {
            return;
        }
        ActionResult result = pending.resolve(responses);
        if (action == Action.FUTURE) {
            showFuture(result.getFutureCards());
        } else if (action == Action.SOUNDCHECK) {
            say("soundcheck", actor.getName(), result.getKittenCount());
        } else {
            announceCard(actor, pending.getCard());
        }
    }

    private boolean returnToActor(Player actor) throws IOException {
        say("handoff", actor.getName());
        if (!waitForEnter("handoff.retry")) {
            return false;
        }
        clearScreen();
        return true;
    }

    private void showFuture(List<String> cards) throws IOException {
        say("future.cards", messages.cards(cards));
        say("future.hide");
        waitForEnter("future.retry");
        clearScreen();
    }

    private void playCatPair(Game game, Player actor) throws IOException {
        List<String> pairs = game.availableCatPairs();
        if (pairs.isEmpty()) {
            say("error.NEED_PAIR");
            return;
        }
        List<Integer> targets = game.catPairTargets();
        if (targets.isEmpty()) {
            say("pair.noTarget");
            return;
        }
        say("pair.list");
        listCards(pairs);
        Integer pairChoice = readNumber("pair.choose", 1, pairs.size());
        if (pairChoice == null) {
            return;
        }
        say("opponents");
        List<Player> players = game.getPlayers();
        Integer targetSeat = chooseOpponent(players, targets);
        if (targetSeat == null) {
            return;
        }
        String cat = pairs.get(pairChoice - 1);
        PendingAction pending = game.declareCatPair(cat, targetSeat);
        List<Integer> responses = readResponses(game, actor, pending);
        if (responses == null || resolveCancellation(pending, responses)) {
            return;
        }
        ActionResult result = pending.resolve(responses);
        say("pair.played", actor.getName(), messages.card(cat));
        if (result.getStolenCard().isEmpty()) {
            say("pair.noTarget");
            return;
        }
        say("pair.taken", players.get(targetSeat).getName());
        if (!returnToActor(actor)) {
            return;
        }
        say("pair.reveal", messages.card(result.getStolenCard().orElseThrow()));
        say("pair.hide");
        waitForEnter("handoff.retry");
        clearScreen();
    }

    private void playFavor(Game game, Player actor) throws IOException {
        List<Integer> targets = game.favorTargets();
        if (targets.isEmpty()) {
            say("favor.noTarget");
            return;
        }
        List<Player> players = game.getPlayers();
        Integer seat = chooseOpponent(players, targets);
        if (seat == null) {
            return;
        }
        Player donor = players.get(seat);
        PendingAction pending = game.declareFavor(seat);
        List<Integer> responses = readResponses(game, actor, pending);
        if (responses == null || resolveCancellation(pending, responses)) {
            return;
        }
        clearScreen();
        say("handoff", seatLabel(donor, seat));
        if (!waitForEnter("handoff.retry")) {
            return;
        }
        List<String> hand = pending.favorChoices(responses);
        if (hand.isEmpty()) {
            pending.resolve(responses);
            say("favor.noTarget");
            say("favor.back", actor.getName());
            return;
        }
        listCards(hand);
        Integer card = readNumber("favor.choose", 1, hand.size());
        clearScreen();
        if (card != null) {
            pending.resolve(responses, card - 1);
            say("favor.back", actor.getName());
        }
    }

    private List<Integer> readResponses(Game game, Player actor, PendingAction pending) throws IOException {
        List<Player> players = game.getPlayers();
        List<Integer> living = new ArrayList<>();
        for (int seat = 0; seat < players.size(); seat++) {
            if (players.get(seat).isAlive()) {
                living.add(seat);
            }
        }
        clearScreen();
        say("nope.declared", actor.getName(), messages.card(pending.getCard()));
        List<Integer> responses = new ArrayList<>();
        int passes = 0;
        int next = 0;
        while (passes < living.size()) {
            int seat = living.get(next);
            String responder = seatLabel(players.get(seat), seat);
            say("nope.prompt", responder, messages.text("command.nope"));
            String line = input.readLine();
            if (line == null) {
                return null;
            }
            if (line.isBlank()) {
                passes++;
            } else if (messages.isNopeResponse(line)) {
                responses.add(seat);
                try {
                    pending.validateResponses(responses);
                } catch (GameActionException rejected) {
                    responses.remove(responses.size() - 1);
                    say("error." + rejected.getReason().name());
                    continue;
                }
                say("nope.staged", responder, messages.card("Nope"));
                passes = 0;
            } else {
                say("nope.retry", messages.text("command.nope"));
                continue;
            }
            next = (next + 1) % living.size();
        }
        return responses;
    }

    private boolean resolveCancellation(PendingAction pending, List<Integer> responses) {
        if (!pending.isCanceledBy(responses)) {
            return false;
        }
        pending.resolve(responses);
        say("nope.canceled", messages.card(pending.getCard()));
        return true;
    }

    private void listCards(List<String> cards) {
        for (int i = 0; i < cards.size(); i++) {
            output.println((i + 1) + ". " + messages.card(cards.get(i)));
        }
    }

    private Integer chooseOpponent(List<Player> players, List<Integer> seats) throws IOException {
        for (int i = 0; i < seats.size(); i++) {
            int seat = seats.get(i);
            output.println((i + 1) + ". " + seatLabel(players.get(seat), seat));
        }
        Integer choice = readNumber("opponent.choose", 1, seats.size());
        return choice == null ? null : seats.get(choice - 1);
    }

    private boolean waitForEnter(String retryKey) throws IOException {
        String line;
        while ((line = input.readLine()) != null) {
            if (line.isEmpty()) {
                return true;
            }
            say(retryKey);
        }
        return false;
    }

    private String seatLabel(Player player, int seat) {
        return messages.text("seat", player.getName(), seat + 1);
    }

    private void clearScreen() {
        output.print("\033[2J\033[H");
    }

    private void openPrivateScreen() {
        output.print("\033[?1049h");
    }

    private void restorePublicScreen() {
        clearScreen();
        output.print("\033[?1049l");
    }

    private void showDrawResult(Game game, Player player) {
        if (game.needsReinsertion()) {
            say("draw.defuse", player.getName());
            return;
        }
        boolean eliminated = game.getPlayers().stream()
                .anyMatch(p -> p.getId() == player.getId() && !p.isAlive());
        say(eliminated ? "draw.eliminated" : "draw.card", player.getName());
    }

    private Integer readNumber(String promptKey, int low, int high) throws IOException {
        say("number.prompt", messages.text(promptKey), low, high);
        String line;
        while ((line = input.readLine()) != null) {
            try {
                int value = Integer.parseInt(line.trim());
                if (value >= low && value <= high) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Invalid numbers and out-of-range values share a retry prompt.
            }
            say("number.retry", low, high);
        }
        return null;
    }
}
