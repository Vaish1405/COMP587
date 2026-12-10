package thermo;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

/** Checks the test harness itself; these are not MyThermo acceptance tests. */
public class RunnerSafetyTest {
    @Rule
    public TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void H01_capturesStandardErrorAndNonzeroExitFromAPathWithSpaces() throws Exception {
        Path script = temporary.newFile("error fixture.py").toPath();
        Files.writeString(script, "import sys\nprint('explain this error', file=sys.stderr)\nsys.exit(7)\n");
        CliRunner.Result result = new CliRunner().runScript(script, 5000);
        assertEquals(7, result.exitCode());
        assertTrue(result.output(), result.output().contains("explain this error"));
    }

    @Test
    public void H02_stopsAHungProcess() throws Exception {
        Path script = temporary.newFile("slow fixture.py").toPath();
        Path pidFile = script.resolveSibling("child-pid.txt");
        Files.writeString(script, "import os, time\nfrom pathlib import Path\n"
                + "Path('child-pid.txt').write_text(str(os.getpid()))\ntime.sleep(60)\n");
        CliRunner runner = new CliRunner();
        long started = System.nanoTime();
        IOException error = assertThrows(IOException.class,
                () -> runner.runScript(script, 1500));
        assertTrue(error.getMessage(), error.getMessage().contains("timed out"));
        assertTrue("Timeout handling took too long",
                TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started) < 5000);
        assertTrue("The fixture should have started before the timeout", Files.exists(pidFile));
        long pid = Long.parseLong(Files.readString(pidFile));
        assertFalse("Timed-out Python process is still alive",
                ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false));
    }

    @Test
    public void H03_largeErrorOutputDoesNotBlockTheRunner() throws Exception {
        Path script = temporary.newFile("large output fixture.py").toPath();
        Files.writeString(script, "import sys\nsys.stderr.write('x' * 100000)\nsys.exit(2)\n");
        CliRunner.Result result = new CliRunner().runScript(script, 5000);
        assertEquals(2, result.exitCode());
        assertEquals(100000, result.output().length());
    }
}
