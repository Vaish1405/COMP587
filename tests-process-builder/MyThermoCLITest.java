import org.junit.Test;


import static org.junit.Assert.*;

public class MyThermoCLITest {
    // Run the CLI and collect normal output and error messages.
    private String runApp(int expectedExitCode, String... arguments) throws Exception {
        ApplicationRunner.Result result = ApplicationRunner.run(arguments);
        assertFalse("MyThermo did not finish within 10 seconds", result.timedOut);
        assertEquals(result.output, expectedExitCode, result.exitCode);
        return result.output;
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

    @Test
    public void testQuestionMarkHelpAndDescriptions() throws Exception {
        String output = runApp(0, "?");
        assertTrue(output.contains("-rmin"));
        assertTrue(output.contains("-rmax"));
        assertTrue(output.contains("-tmpr"));
        assertTrue(output.contains("-tstart"));
        assertTrue(output.contains("-tend"));
        assertTrue(output.contains("--reset"));
        assertTrue(output.contains("--show"));
        assertTrue(output.contains("minimum range temperature"));
        assertTrue(output.contains("maximum range temperature"));
        assertTrue(output.contains("specific temperature to schedule"));
        assertTrue(output.contains("schedule start time"));
        assertTrue(output.contains("optional schedule end time"));
        assertTrue(output.contains("restore defaults and cancel"));
        assertTrue(output.contains("display the saved thermostat setting"));
        assertTrue(output.contains("interactive mode"));
        assertTrue(output.contains("Ctrl+C"));
    }

    @Test
    public void testScheduledOutputIsHHMMNotDate() throws Exception {
        String output = runApp(0, "-tmpr", "70", "-tstart", "08:00", "-tend", "09:30");
        assertTrue(output.contains("08:00 till 09:30"));
        assertFalse(output.contains("1900-01-01"));
    }

    @Test
    public void testDocumentedExamplesAndPersistence() throws Exception {
        java.nio.file.Path state = ApplicationRunner.freshState();
        try {
            assertEquals(0, ApplicationRunner.run(state, "-rmin", "65", "-rmax", "75").exitCode);
            ApplicationRunner.Result shown = ApplicationRunner.run(state, "--show");
            assertEquals(0, shown.exitCode);
            assertEquals("Current range: 65 - 75", shown.output.trim());
            assertEquals(0, ApplicationRunner.run(state, "-tmpr", "70", "-tstart", "08:00").exitCode);
            shown = ApplicationRunner.run(state, "--show");
            assertEquals("Current scheduled temperature: 70 starting 08:00", shown.output.trim());
        } finally {
            ApplicationRunner.deleteState(state);
        }
    }
}
