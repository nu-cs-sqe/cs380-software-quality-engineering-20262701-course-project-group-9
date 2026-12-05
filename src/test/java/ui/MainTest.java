package ui;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Isolated("Exercises the launcher through standard input and output")
class MainTest {
    @Test
    void launcherStartsASpanishGameAtTheSelectedSeat() throws IOException {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream transcript = new ByteArrayOutputStream();
        byte[] input = "es\n2\nAna\nJosé\n2\n".getBytes(StandardCharsets.UTF_8);
        try (PrintStream screen = new PrintStream(transcript, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input));
            System.setOut(screen);
            Main.main(new String[0]);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
        assertTrue(transcript.toString(StandardCharsets.UTF_8).contains("Turno de José."));
    }
}
