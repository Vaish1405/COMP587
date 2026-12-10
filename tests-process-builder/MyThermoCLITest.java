import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class MyThermoCLITest {
    // Change to "py", "python3", or Python's full path if needed.
    private static final String PYTHON = "python";
    private static final String APP = "../application-process-builder/MyThermo.py";

    // Run the CLI and collect normal output and error messages.
    private String runApp(int expectedExitCode, String... arguments) throws Exception {
        List<String> command = new ArrayList<>(Arrays.asList(PYTHON, APP));
        command.addAll(Arrays.asList(arguments));
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(true);
        Process process = builder.start();

        try {
            assertTrue("MyThermo did not finish within 10 seconds",
                    process.waitFor(10, TimeUnit.SECONDS));
            String output = new String(process.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8);
            assertEquals(output, expectedExitCode, process.exitValue());
            return output;
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    @Test
    public void testHelpMessage() throws Exception {
        String output = runApp(0, "--help");
        assertTrue(output.contains("MyThermo Command Line Thermostat"));
        assertTrue(output.contains("-tmpr"));
        assertTrue(output.contains("--reset"));
    }

    @Test
    public void testInvalidInputResponse() throws Exception {
        String output = runApp(2, "-invalidarg");
        assertTrue(output.contains("unrecognized arguments"));
        assertTrue(output.contains("-invalidarg"));
    }

    @Test
    public void testMissingStartTimeMessage() throws Exception {
        String output = runApp(2, "-tmpr", "70");
        assertTrue(output.contains("Start time is required"));
        assertTrue(output.contains("HH:MM"));
    }

    @Test
    public void testInvalidTimeMessage() throws Exception {
        String output = runApp(2, "-tmpr", "70", "-tstart", "25:00");
        assertTrue(output.contains("Invalid time format"));
        assertTrue(output.contains("HH:MM"));
    }

    @Test
    public void testInvalidTemperatureMessage() throws Exception {
        String output = runApp(2, "-tmpr", "80", "-tstart", "08:00");
        assertTrue(output.contains("Temperature must be between 62 and 78"));
    }

    @Test
    public void testRangeConfirmation() throws Exception {
        String output = runApp(0, "-rmin", "65", "-rmax", "75");
        assertTrue(output.contains("Range 65 - 75 is set"));
    }

    @Test
    public void testScheduleGivesCancellationGuidance() throws Exception {
        String output = runApp(0, "-tmpr", "70", "-tstart", "08:00");
        assertTrue(output.contains("temperature is set to 70"));
        assertTrue(output.contains("08:00"));
        assertTrue(output.contains("To cancel"));
        assertTrue(output.contains("--reset"));
    }

    @Test
    public void testResetConfirmation() throws Exception {
        String output = runApp(0, "--reset");
        assertTrue(output.contains("reset to defaults 69, 73"));
    }
}
