import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Small reusable ProcessBuilder wrapper. Each caller may supply an isolated state file. */
public final class ApplicationRunner {
    public static final long PROTECTIVE_TIMEOUT_SECONDS = 10;
    private static final String APP = "../application-process-builder/MyThermo.py";
    public static final class Result {
        public final String output; public final int exitCode; public final long nanos; public final boolean timedOut;
        Result(String output, int exitCode, long nanos, boolean timedOut) { this.output=output; this.exitCode=exitCode; this.nanos=nanos; this.timedOut=timedOut; }
        public double millis() { return nanos / 1_000_000.0; }
    }
    public static String python() {
        String configured = System.getProperty("mythermo.python", System.getenv("MYTHERMO_PYTHON"));
        if (configured != null && !configured.isBlank()) return configured;
        return System.getProperty("os.name").toLowerCase().contains("win") ? "python" : "python3";
    }
    public static Path freshState() throws IOException { return Files.createTempDirectory("mythermo-test-").resolve("state.json"); }
    public static void deleteState(Path state) throws IOException {
        Path directory = state.getParent();
        Files.deleteIfExists(state);
        if (directory != null) Files.deleteIfExists(directory);
    }
    public static Result run(String... args) throws Exception {
        Path state = freshState();
        try { return run(state, args); } finally { deleteState(state); }
    }
    public static Result run(Path state, String... args) throws Exception {
        List<String> command = new ArrayList<>(List.of(python(), APP)); command.addAll(List.of(args));
        ProcessBuilder builder = new ProcessBuilder(command); builder.redirectErrorStream(true);
        builder.environment().put("MYTHERMO_STATE_FILE", state.toAbsolutePath().toString());
        long started = System.nanoTime(); Process process = builder.start();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Thread reader = new Thread(() -> { try { process.getInputStream().transferTo(bytes); } catch (IOException ignored) {} });
        reader.setDaemon(true);
        reader.start(); boolean done = process.waitFor(PROTECTIVE_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        if (!done) {
            process.destroyForcibly();
            process.waitFor(1, TimeUnit.SECONDS);
        }
        // Closing the pipe unblocks a defective/indefinitely blocked reader; never join forever.
        process.getInputStream().close();
        reader.join(TimeUnit.SECONDS.toMillis(1));
        return new Result(bytes.toString(StandardCharsets.UTF_8), done ? process.exitValue() : -1, System.nanoTime()-started, !done);
    }
}
