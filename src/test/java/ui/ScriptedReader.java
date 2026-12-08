package ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;

/** Fails a test if the game keeps prompting after the scripted keyboard reaches EOF. */
class ScriptedReader extends BufferedReader {
    // A nested prompt and the enclosing turn loop may each observe EOF once.
    private static final int MAX_EOF_READS = 2;
    private int eofReads;

    ScriptedReader(Reader input) {
        super(input);
    }

    @Override
    public String readLine() throws IOException {
        String line = super.readLine();
        if (line == null && ++eofReads > MAX_EOF_READS) {
            throw new AssertionError("Game continued reading after the keyboard reached EOF");
        }
        return line;
    }
}
