package ui;

import domain.Game;
import domain.Player;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Reads localized choices and manages private views on the shared terminal. */
final class ConsolePrompts {
    enum Response { PASS, NOPE }

    private final BufferedReader input;
    private final PrintStream output;
    private Messages messages = new Messages(Locale.ENGLISH);

    ConsolePrompts(BufferedReader input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    void say(String key, Object... arguments) {
        output.println(messages.text(key, arguments));
    }

    private String inAllLanguages(List<Messages> choices, String key) {
        return choices.stream().map(choice -> choice.text(key)).collect(Collectors.joining(" / "));
    }

    boolean chooseLanguage() throws IOException {
        List<Messages> choices = Messages.available();
        while (true) {
            showLanguages(choices);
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

    private void showLanguages(List<Messages> choices) {
        output.println(inAllLanguages(choices, "language.choose"));
        for (int i = 0; i < choices.size(); i++) {
            Messages choice = choices.get(i);
            output.println((i + 1) + ". " + choice.text("language.name") + " [" + choice.tag() + "]");
        }
        output.println(inAllLanguages(choices, "language.default"));
    }

    String readName(int seat) throws IOException {
        say("setup.name", seat);
        String name = input.readLine();
        if (name == null) {
            return null;
        }
        return name.trim().isEmpty() ? messages.text("setup.default", seat) : name;
    }

    String card(String id) {
        return messages.card(id);
    }

    String readTurnAction(Game game, Player player) throws IOException {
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

    Integer readPrivatePosition(int pileSize) throws IOException {
        openPrivateScreen();
        try {
            return readNumber("reinsert", 0, pileSize);
        } finally {
            restorePublicScreen();
        }
    }

    boolean returnToActor(Player actor) throws IOException {
        say("handoff", actor.getName());
        if (!waitForEnter("handoff.retry")) {
            return false;
        }
        clearScreen();
        return true;
    }

    void showFuture(List<String> cards) throws IOException {
        say("future.cards", messages.cards(cards));
        say("future.hide");
        waitForEnter("future.retry");
        clearScreen();
    }

    Response readResponse(String responder) throws IOException {
        String command = messages.text("command.nope");
        while (true) {
            say("nope.prompt", responder, command);
            String line = input.readLine();
            if (line == null) {
                return null;
            }
            if (line.isBlank()) {
                return Response.PASS;
            }
            if (messages.isNopeResponse(line)) {
                return Response.NOPE;
            }
            say("nope.retry", command);
        }
    }

    boolean handOffToDonor(Player donor, int seat) throws IOException {
        clearScreen();
        say("handoff", seatLabel(donor, seat));
        return waitForEnter("handoff.retry");
    }

    void revealStolenCard(Player actor, String card) throws IOException {
        if (returnToActor(actor)) {
            say("pair.reveal", messages.card(card));
            say("pair.hide");
            waitForEnter("handoff.retry");
            clearScreen();
        }
    }

    Integer chooseGift(List<String> hand) throws IOException {
        listCards(hand);
        Integer card = readNumber("favor.choose", 1, hand.size());
        clearScreen();
        return card;
    }

    String choosePair(List<String> pairs) throws IOException {
        say("pair.list");
        listCards(pairs);
        Integer choice = readNumber("pair.choose", 1, pairs.size());
        return choice == null ? null : pairs.get(choice - 1);
    }

    private void listCards(List<String> cards) {
        for (int i = 0; i < cards.size(); i++) {
            output.println((i + 1) + ". " + messages.card(cards.get(i)));
        }
    }

    Integer chooseOpponent(List<Player> players, List<Integer> seats) throws IOException {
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

    String seatLabel(Player player, int seat) {
        return messages.text("seat", player.getName(), seat + 1);
    }

    void clearScreen() {
        output.print("\033[2J\033[H");
    }

    private void openPrivateScreen() {
        output.print("\033[?1049h");
    }

    private void restorePublicScreen() {
        clearScreen();
        output.print("\033[?1049l");
    }

    Integer readNumber(String promptKey, int low, int high) throws IOException {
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
