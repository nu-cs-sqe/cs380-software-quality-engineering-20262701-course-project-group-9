package ui;

import domain.Game;
import domain.Player;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class ConsolePrivacyTest {
    private static final String ENTER_PRIVATE_SCREEN = "\033[?1049h";
    private static final String RESTORE_PUBLIC_SCREEN = "\033[?1049l";
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ConsoleGame console(String script, boolean failAtEnd) {
        PrintStream terminal = new PrintStream(output, true, StandardCharsets.UTF_8);
        return new ConsoleGame(echoingKeyboard(script, failAtEnd, terminal), terminal);
    }

    private static BufferedReader echoingKeyboard(String script, boolean failAtEnd, PrintStream terminal) {
        return new ScriptedReader(new StringReader(script)) {
            @Override
            public String readLine() throws IOException {
                String line = super.readLine();
                if (line != null) {
                    terminal.println(line);
                } else if (failAtEnd) {
                    throw new IOException("Keyboard disconnected");
                }
                return line;
            }
        };
    }

    private Game game(List<String> hand, String... deck) {
        return new Game(List.of(new Player(0, "A", hand), new Player(1, "B")), List.of(deck), 0);
    }

    private String privateDisplay() {
        String transcript = output.toString(StandardCharsets.UTF_8);
        int entered = transcript.indexOf(ENTER_PRIVATE_SCREEN);
        int restored = transcript.indexOf(RESTORE_PUBLIC_SCREEN);
        assertTrue(entered >= 0 && restored > entered, "The private view must be opened and closed");
        String display = transcript.substring(entered, restored);
        assertTrue(display.contains("\033[2J"), "Clear the private view before handing back the terminal");
        return display;
    }

    private String publicDisplayAfterward() {
        String transcript = output.toString(StandardCharsets.UTF_8);
        return transcript.substring(transcript.indexOf(RESTORE_PUBLIC_SCREEN) + RESTORE_PUBLIC_SCREEN.length());
    }

    @ParameterizedTest
    @ValueSource(strings = {"draw", "skip"})
    void handStaysPrivateThroughTheNextCommand(String command) throws IOException {
        Game game = game(List.of("Skip", "Secret"), "Drawn");
        console("hand\n" + command + "\n\n\n", false).play(game);

        String display = privateDisplay();
        assertTrue(display.contains("Hand: [Skip, Secret]"));
        assertTrue(display.indexOf(command + "\n") > display.indexOf("Hand:"));
        String publicText = publicDisplayAfterward();
        assertFalse(publicText.contains("Secret"));
        assertTrue(publicText.contains("B's turn"));
        if (command.equals("skip")) {
            assertTrue(publicText.contains("B (seat 2), enter"));
        }
        assertEquals(1, game.getCurrentPlayer().getId());
    }

    @Test
    void reinsertionAndItsRetryStayPrivate() throws IOException {
        Game game = game(List.of("Defuse"), "Exploding Kitten", "Skip");
        console("draw\n9\n1\ndraw\n", false).play(game);

        String display = privateDisplay();
        assertTrue(display.contains("Reinsert the kitten"));
        assertTrue(display.contains("\n9\n"));
        assertTrue(display.contains("\n1\n"));
        assertTrue(publicDisplayAfterward().contains("B's turn"));
        assertEquals(List.of("Skip"), game.getPlayers().get(1).getHand());
    }

    @ParameterizedTest
    @CsvSource({"hand,false", "hand,true", "draw,false", "draw,true"})
    void interruptedPrivateInputRestoresTheScreen(String command, boolean failAtEnd) throws IOException {
        Game game = game(List.of("Defuse"), "Exploding Kitten");
        ConsoleGame cli = console(command + "\n", failAtEnd);
        if (failAtEnd) {
            assertThrows(IOException.class, () -> cli.play(game));
        } else {
            cli.play(game);
        }

        assertTrue(privateDisplay().contains(command.equals("hand") ? "Hand: [Defuse]" : "Reinsert the kitten"));
        assertEquals("", publicDisplayAfterward());
        assertEquals(List.of("Defuse"), game.getCurrentPlayer().getHand());
        assertEquals(command.equals("draw"), game.needsReinsertion());
    }
}
