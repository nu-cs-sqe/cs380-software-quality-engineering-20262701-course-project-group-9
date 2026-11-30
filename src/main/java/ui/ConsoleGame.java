package ui;

import domain.Game;
import domain.GameActionException;
import domain.GameSetup;
import domain.Player;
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
        Integer count = readNumber("setup.count", 2, 5);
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
                Integer position = readNumber("reinsert", 0, game.getDrawPileSize());
                if (position == null) {
                    return;
                }
                game.reinsertKitten(position);
                continue;
            }
            Player player = game.getCurrentPlayer();
            say("turn", player.getName(), messages.menu(), game.getTurnsRemaining());
            String command = input.readLine();
            if (command == null) {
                return;
            }
            takeAction(game, player, messages.command(command));
        }
        say("win", game.getWinner().orElseThrow().getName());
    }

    private void takeAction(Game game, Player player, String command) throws IOException {
        try {
            switch (command) {
                case "hand":
                    say("hand", messages.cards(player.getHand()));
                    break;
                case "skip":
                    game.skip();
                    announceCard(player, "Skip");
                    break;
                case "future":
                    playSeeTheFuture(game);
                    break;
                case "shuffle":
                    game.shuffle();
                    announceCard(player, "Shuffle");
                    break;
                case "favor":
                    playFavor(game, player);
                    break;
                case "soundcheck":
                    say("soundcheck", player.getName(), game.soundcheck());
                    break;
                case "second":
                    game.secondChance();
                    announceCard(player, "Second Chance");
                    break;
                case "attack":
                    game.attack();
                    announceCard(player, "Attack");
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

    private void playSeeTheFuture(Game game) throws IOException {
        say("future.cards", messages.cards(game.seeTheFuture()));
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
        String stolen = game.catPair(cat, targetSeat);
        say("pair.played", actor.getName(), messages.card(cat));
        say("pair.taken", players.get(targetSeat).getName());
        say("handoff", actor.getName());
        if (!waitForEnter("handoff.retry")) {
            return;
        }
        clearScreen();
        say("pair.reveal", messages.card(stolen));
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
        clearScreen();
        say("handoff", seatLabel(donor, seat));
        if (!waitForEnter("handoff.retry")) {
            return;
        }
        List<String> hand = donor.getHand();
        listCards(hand);
        Integer card = readNumber("favor.choose", 1, hand.size());
        clearScreen();
        if (card != null) {
            game.favor(seat, card - 1);
            say("favor.back", actor.getName());
        }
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
