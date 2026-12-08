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
        return new ConsoleGame(new ScriptedReader(new StringReader(script)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
    }

    private String transcript() {
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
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
        int pastLastLanguage = Messages.available().size() + 1;
        console("0\n" + pastLastLanguage + "\nunknown\n" + choice + "\n5\n2\n\nJosé\n3\n1\n").start();
        String text = transcript();
        assertEquals(4, text.split("Español", -1).length - 1);
        assertTrue(text.contains("¿Cuántas personas van a jugar?"));
        assertTrue(text.contains("Escribe un número entre 2 y 4."));
        assertTrue(text.contains("Escribe un número entre 1 y 2."));
        assertTrue(text.contains("Turno de Jugador 1"));
        assertFalse(text.contains("How many players?"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void sameDeckSameWinnerInBothLanguages(String tag) throws IOException {
        boolean spanish = tag.equals("es");
        String actions = spanish ? "MANO\natacar\nsaltar\n\n\nrobar\n" : "hand\nattack\nskip\n\n\ndraw\n";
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
        ConsoleGame ui = console("es\nfuturo\n\n\n\nno\n\nrobar\n-1\n1\n");
        Game game = new Game(List.of(new Player(0, "美咲", List.of("See the Future", "Defuse")),
                new Player(1, "José")), List.of("Exploding Kitten", "Favor"), 0);
        assertTrue(ui.chooseLanguage());
        ui.play(game);
        String text = transcript();
        assertTrue(text.contains("Próximas cartas: [Gatito explosivo, Favor]"));
        assertTrue(text.contains("Pulsa Intro sin escribir nada."));
        int reveal = text.indexOf("Próximas cartas:");
        assertTrue(text.indexOf("\033[2J\033[H", reveal) > reveal);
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

    @Test
    void chooserGivesBilingualInstructionsBeforeAndAfterAnInvalidChoice() throws IOException {
        console("xyz\nes\n").start();
        String[] attempts = transcript().split("Choose a language / Elige un idioma", -1);
        assertEquals(3, attempts.length);
        for (int attempt = 1; attempt <= 2; attempt++) {
            assertTrue(attempts[attempt].contains("\n1. English [en]\n2. Español [es]\n"));
            assertTrue(attempts[attempt].contains("Enter for English / Intro para inglés"));
        }
        assertTrue(attempts[1].contains("Choose a listed number or language code. / "
                + "Elige un número o un código de idioma de la lista."));
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void winningPairClearsPrivateRevealThenAnnouncesWinnerAndStops(String language) throws IOException {
        boolean spanish = language.equals("es");
        String pair = (spanish ? "par" : "pair") + "\n1\n1\n\n\n\n\n";
        String nextCommand = spanish ? "robar" : "draw";
        BufferedReader input = new ScriptedReader(new StringReader(language + "\n" + pair + pair + nextCommand + "\n"));
        ConsoleGame ui = new ConsoleGame(input, new PrintStream(bytes, true, StandardCharsets.UTF_8));
        Game game = new Game(List.of(new Player(0, "Ana", List.of("Tacocat", "Tacocat", "Beard Cat", "Beard Cat")),
                new Player(1, "Bo", List.of("Attack", "Attack"))), List.of("Skip"), 0);
        assertTrue(ui.chooseLanguage());
        ui.play(game);
        String reveal = spanish ? "Carta robada: Ataque" : "Stolen card: Attack";
        String hide = spanish ? "Pulsa Intro para ocultar la carta." : "Press Enter to hide the card.";
        String winner = spanish ? "¡Ana gana al robar dos cartas con pares de gatos!"
                : "Ana wins with two Cat Pair steals!";
        String clear = "\033[2J\033[H";
        assertTrue(transcript().endsWith(clear + reveal + "\n" + hide + "\n" + clear + winner + "\n"));
        assertEquals(1, game.getDrawPileSize());
        assertEquals(nextCommand, input.readLine());
    }

    @Test
    void spanishCatPairRevealsTheStolenCardOnlyBetweenScreenClears() throws IOException {
        ConsoleGame ui = console("es\npar\n1\n1\n\n\n\n\n");
        Game game = new Game(List.of(new Player(0, "Ana", List.of("Tacocat", "Tacocat")),
                new Player(1, "José", List.of("Attack"))), List.of("Skip"), 0);
        assertTrue(ui.chooseLanguage());
        ui.play(game);
        assertEquals(List.of("Attack"), game.getPlayers().get(0).getHand());
        assertTrue(game.getPlayers().get(1).getHand().isEmpty());
        String text = transcript();
        assertTrue(text.contains("Elige un par de gatos:\n1. Gato taco"));
        assertTrue(text.contains("Elige un oponente:\n1. José (asiento 2)"));
        assertTrue(text.contains("Ana jugó un par de Gato taco.\nSe le quitó una carta al azar a José."));
        String clear = "\033[2J\033[H";
        assertTrue(text.contains("Pasa el teclado a Ana. Pulsa Intro para continuar.\n" + clear
                + "Carta robada: Ataque\nPulsa Intro para ocultar la carta.\n" + clear));
        assertFalse(text.contains("Attack"));
    }

    @Test
    void spanishFavorReturnsTheKeyboardAfterTheDonorChooses() throws IOException {
        ConsoleGame ui = console("es\nfavor\n1\n\n\n\n1\n");
        Game game = new Game(List.of(new Player(0, "Ana", List.of("Favor")),
                new Player(1, "José", List.of("Attack"))), List.of("Skip"), 0);
        assertTrue(ui.chooseLanguage());
        ui.play(game);
        assertEquals(List.of("Attack"), game.getPlayers().get(0).getHand());
        assertTrue(game.getPlayers().get(1).getHand().isEmpty());
        String text = transcript();
        assertTrue(text.contains("Pasa el teclado a José (asiento 2). Pulsa Intro para continuar.\n1. Ataque"));
        assertTrue(text.contains("Elige la carta que vas a dar."));
        assertTrue(text.contains("Devuelve el teclado a Ana."));
    }

    @Test
    void spanishShuffleOriginalCardsAndAttackUseTheSameGameRules() throws IOException {
        ConsoleGame ui = console("es\nsonido\n\n\nsegunda\n\n\nbarajar\n\n\natacar\n\n\n");
        Game game = new Game(List.of(new Player(0, "Ana", List.of("Soundcheck", "Second Chance", "Shuffle", "Attack")),
                new Player(1, "José")), List.of("Exploding Kitten"), 0);
        assertTrue(ui.chooseLanguage());
        ui.play(game);
        String text = transcript();
        assertTrue(text.contains("Ana jugó Prueba de sonido. Gatitos explosivos detectados: 1"));
        assertTrue(text.contains("Ana jugó Segunda oportunidad."));
        assertTrue(text.contains("Ana jugó Barajar."));
        assertTrue(text.contains("Ana jugó Ataque."));
        assertTrue(text.contains("Turno de José. Escribe robar, saltar, futuro, barajar, favor, sonido, "
                + "segunda, atacar, par o mano (turnos restantes: 2):"));
        assertTrue(game.getPlayers().get(0).getHand().isEmpty());
        assertEquals(2, game.getTurnsRemaining());
    }

    @Test
    void spanishRetriesUnknownCommandsAndAnEmptyPile() throws IOException {
        ConsoleGame ui = console("es\nxyz\nrobar\npar\n");
        Game game = new Game(List.of(new Player(0, "Ana"), new Player(1, "José")), List.of(), 0);
        assertTrue(ui.chooseLanguage());
        ui.play(game);
        String text = transcript();
        assertTrue(text.contains("Comando desconocido."));
        assertTrue(text.contains("La pila de robo está vacía."));
        assertTrue(text.contains("Necesitas dos cartas de gato iguales."));
        assertEquals(0, game.getCurrentPlayer().getId());
    }

    @Test
    void aNewBundleCanSupplyCommandsAndCardLabels() {
        Messages french = new Messages(java.util.Locale.forLanguageTag("qaa"));
        assertEquals("Français", french.text("language.name"));
        assertEquals("Passer", french.card("Skip"));
        assertEquals("skip", french.command("  PASSER  "));
        assertEquals("skip", french.command(" skip "));
        assertEquals("Custom Card", french.card("Custom Card"));
    }

    private Properties readProperties(String file) throws IOException {
        Properties values = new Properties();
        try (InputStream stream = getClass().getResourceAsStream("/i18n/" + file);
                InputStreamReader reader = new InputStreamReader(java.util.Objects.requireNonNull(stream, file),
                        StandardCharsets.UTF_8)) {
            values.load(reader);
        }
        return values;
    }
}
