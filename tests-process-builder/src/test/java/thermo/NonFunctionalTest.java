package thermo;

import org.junit.Test;

import static org.junit.Assert.*;

public class NonFunctionalTest {
    @Test
    public void NF_P01_commandsFinishWithinTheLocalResponseTarget() throws Exception {
        CliRunner runner = new CliRunner();
        runner.run(); // One warm-up; interpreter startup remains included in each sample.
        int samples = runner.number("startup.samples");
        int limit = runner.number("startup.max.ms");
        long total = 0;
        long maximum = 0;
        for (int i = 0; i < samples; i++) {
            CliRunner.Result result = runner.run();
            assertEquals(result.output(), 0, result.exitCode());
            assertTrue(result.output(), result.output().contains("Range 69 - 73"));
            total += result.elapsedMs();
            maximum = Math.max(maximum, result.elapsedMs());
            assertTrue("Sample " + (i + 1) + " took " + result.elapsedMs()
                    + " ms; local target is " + limit + " ms.", result.elapsedMs() <= limit);
        }
        System.out.printf("NF-P01: samples=%d, average=%.1f ms, maximum=%d ms, limit=%d ms%n",
                samples, total / (double) samples, maximum, limit);
    }

    @Test
    public void NF_R01_repeatedCommandsGiveTheSameFeedback() throws Exception {
        CliRunner runner = new CliRunner();
        String[][] commands = {{"--help"}, {"-rmin", "65", "-rmax", "75"},
                {"-invalidarg"}};
        int[] exits = {0, 0, 2};
        for (int c = 0; c < commands.length; c++) {
            CliRunner.Result first = runner.run(commands[c]);
            assertEquals(first.output(), exits[c], first.exitCode());
            for (int i = 0; i < runner.number("reliability.repetitions"); i++) {
                CliRunner.Result next = runner.run(commands[c]);
                assertEquals(next.output(), first.exitCode(), next.exitCode());
                assertEquals(first.output(), next.output());
            }
        }
    }

    @Test
    public void NF_R02_validCommandsStillWorkAfterRejectedCommands() throws Exception {
        CliRunner runner = new CliRunner();
        for (int i = 0; i < runner.number("reliability.repetitions"); i++) {
            CliRunner.Result invalid = runner.run("-tmpr", "70", "-tstart", "25:00");
            assertEquals(invalid.output(), 2, invalid.exitCode());
            assertTrue(invalid.output(), invalid.output().contains("HH:MM"));
            CliRunner.Result valid = runner.run("-tmpr", "70", "-tstart", "08:00");
            assertEquals(valid.output(), 0, valid.exitCode());
            assertTrue(valid.output(), valid.output().contains("temperature is set to 70"));
            assertFalse(valid.output(), valid.output().contains("Traceback"));
        }
    }

    @Test
    public void NF_U21_shortAndLongHelpAgree() throws Exception {
        CliRunner runner = new CliRunner();
        CliRunner.Result shortHelp = runner.run("-h");
        CliRunner.Result longHelp = runner.run("--help");
        assertEquals(0, shortHelp.exitCode());
        assertEquals(0, longHelp.exitCode());
        assertEquals(shortHelp.output(), longHelp.output());
    }
}
