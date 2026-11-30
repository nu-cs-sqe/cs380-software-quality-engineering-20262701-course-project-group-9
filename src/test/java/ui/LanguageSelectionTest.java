package ui;

import domain.Game;
import domain.Player;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class LanguageSelectionTest {
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

    private ConsoleGame console(String script) {
        return new ConsoleGame(new BufferedReader(new StringReader(script)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
    }

    private String transcript() {
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void eofAtLanguageMenuStopsBeforeSetup() throws IOException {
        console("").start();
        assertTrue(transcript().contains("English"));
        assertTrue(transcript().contains("Español"));
        assertFalse(transcript().contains("How many players?"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1", " en "})
    void englishChoicesEnterSetup(String choice) throws IOException {
        console(choice + "\n").start();
        assertTrue(transcript().indexOf("English") >= 0);
        assertTrue(transcript().indexOf("How many players?") > transcript().indexOf("English"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2", " ES "})
    void spanishSetupLocalizesErrorsAndDefaultNames(String choice) throws IOException {
        console("0\n3\nunknown\n" + choice + "\n1\n2\n\nJosé\n3\n1\n").start();
        String text = transcript();
        assertEquals(4, text.split("Español", -1).length - 1);
        assertTrue(text.contains("¿Cuántas personas van a jugar?"));
        assertTrue(text.contains("Escribe un número entre 2 y 5."));
        assertTrue(text.contains("Escribe un número entre 1 y 2."));
        assertTrue(text.contains("Turno de Jugador 1"));
        assertFalse(text.contains("How many players?"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void sameDeckSameWinnerInBothLanguages(String tag) throws IOException {
        boolean spanish = tag.equals("es");
        String actions = spanish ? "MANO\natacar\nsaltar\nrobar\n" : "hand\nattack\nskip\ndraw\n";
        ConsoleGame ui = console(tag + "\n" + actions);
        Game game = new Game(List.of(new Player(0, "José", List.of("Skip")), new Player(1, "Ana")),
                List.of("Exploding Kitten"), 0);
        assertTrue(ui.chooseLanguage());
        ui.play(game);
        assertEquals("José", game.getWinner().orElseThrow().getName());
        assertTrue(game.getPlayers().get(0).getHand().isEmpty());
        assertEquals(0, game.getDrawPileSize());
        String text = transcript();
        assertTrue(text.contains(spanish ? "Mano: [Saltar]" : "Hand: [Skip]"));
        assertTrue(text.contains(spanish ? "No tienes la carta Ataque." : "No Attack card"));
        assertTrue(text.contains(spanish ? "José jugó Saltar." : "José played Skip."));
        assertTrue(text.contains(spanish ? "¡José gana!" : "José wins!"));
        assertFalse(text.contains(spanish ? "No Attack card" : "No tienes la carta"));
    }

    @Test
    void spanishFutureAndDefuseKeepHiddenCardsAndNamesIntact() throws IOException {
        ConsoleGame ui = console("es\nfuturo\nno\n\nrobar\n-1\n1\n");
        Game game = new Game(List.of(new Player(0, "美咲", List.of("See the Future", "Defuse")),
                new Player(1, "José")), List.of("Exploding Kitten", "Favor"), 0);
        assertTrue(ui.chooseLanguage());
        ui.play(game);
        String text = transcript();
        assertTrue(text.contains("Próximas cartas: [Gatito explosivo, Favor]"));
        assertTrue(text.contains("Pulsa Intro sin escribir nada."));
        assertTrue(text.indexOf("\033[2J\033[H") > text.indexOf("Próximas cartas:"));
        assertTrue(text.contains("Escribe un número entre 0 y 1."));
        assertTrue(text.contains("Turno de José"));
        assertFalse(game.needsReinsertion());
        assertTrue(game.getPlayers().get(0).getHand().isEmpty());
    }

    @Test
    void spanishDefinesEveryEnglishMessageAndPlaceholder() throws IOException {
        Properties english = readProperties("Messages.properties");
        Properties spanish = readProperties("Messages_es.properties");
        assertEquals(english.stringPropertyNames(), spanish.stringPropertyNames());
        Pattern slot = Pattern.compile("\\{\\d+\\}");
        for (String key : english.stringPropertyNames()) {
            assertFalse(spanish.getProperty(key).isBlank(), key);
            assertEquals(slot.matcher(english.getProperty(key)).results().map(MatchResult::group)
                    .collect(Collectors.toSet()), slot.matcher(spanish.getProperty(key)).results()
                    .map(MatchResult::group).collect(Collectors.toSet()), key);
        }
    }

    private Properties readProperties(String file) throws IOException {
        Properties values = new Properties();
        try (InputStream stream = getClass().getResourceAsStream("/i18n/" + file)) {
            assertNotNull(stream, file);
            values.load(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
        return values;
    }
}
