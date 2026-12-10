package thermo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static org.junit.Assert.*;

@RunWith(Parameterized.class)
public class UsabilityTest {
    private final String id;
    private final String arguments;
    private final int expectedExit;
    private final String expectedText;

    public UsabilityTest(String id, String description, String arguments,
                         int expectedExit, String expectedText) {
        this.id = id;
        this.arguments = arguments;
        this.expectedExit = expectedExit;
        this.expectedText = expectedText;
    }

    @Parameterized.Parameters(name = "{0}: {1}")
    public static Collection<Object[]> cases() throws Exception {
        CliRunner runner = new CliRunner();
        Collection<Object[]> cases = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int lineNumber = 0;
        for (String line : Files.readAllLines(runner.project.resolve("cli-cases.txt"))) {
            lineNumber++;
            if (line.isBlank() || line.strip().startsWith("#")) {
                continue;
            }
            String[] columns = line.split("\\|", -1);
            if (columns.length != 5) {
                throw new IllegalArgumentException("cli-cases.txt line " + lineNumber
                        + " needs 5 columns separated by |.");
            }
            for (int i = 0; i < columns.length; i++) {
                columns[i] = columns[i].strip();
            }
            if (columns[0].isEmpty() || !ids.add(columns[0]) || columns[1].isEmpty()
                    || columns[4].isEmpty()) {
                throw new IllegalArgumentException("cli-cases.txt line " + lineNumber
                        + " needs a unique ID, description, and expected text.");
            }
            cases.add(new Object[]{columns[0], columns[1], columns[2],
                    Integer.parseInt(columns[3]), columns[4]});
        }
        if (cases.isEmpty()) {
            throw new IllegalArgumentException("cli-cases.txt must contain at least one test.");
        }
        return cases;
    }

    @Test
    public void givesClearFeedback() throws Exception {
        CliRunner runner = new CliRunner();
        String[] args = arguments.isBlank() ? new String[0] : arguments.split("\\s+");
        CliRunner.Result result = runner.run(args);
        String details = id + " " + arguments + "\n" + result.output();
        assertEquals(details, expectedExit, result.exitCode());
        String output = result.output().toLowerCase(Locale.ROOT);
        assertFalse(details, output.contains("traceback (most recent call last)"));
        assertFalse("Output should not be empty: " + details, output.isBlank());
        for (String fragment : expectedText.split(";", -1)) {
            assertFalse("Empty expected text fragment in " + id, fragment.isBlank());
            assertTrue("Missing '" + fragment.strip() + "': " + details,
                    output.contains(fragment.strip().toLowerCase(Locale.ROOT)));
        }
    }
}
