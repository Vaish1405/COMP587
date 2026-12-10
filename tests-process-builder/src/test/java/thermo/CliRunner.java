package thermo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/** Runs the Python CLI as a separate program. No Python imports are used. */
final class CliRunner {
    final Path project;
    final Path application;
    final Properties settings = new Properties();

    CliRunner() throws IOException {
        Path folder = Path.of(System.getProperty("project.dir",
                System.getProperty("user.dir"))).toAbsolutePath();
        while (folder != null && !Files.isRegularFile(folder.resolve("settings.properties"))) {
            Path child = folder.resolve("tests-process-builder");
            if (Files.isRegularFile(child.resolve("settings.properties"))) {
                folder = child;
                break;
            }
            folder = folder.getParent();
        }
        if (folder == null) {
            throw new IOException("Open tests-process-builder as the project, then run the tests.");
        }
        project = folder;
        try (InputStream input = Files.newInputStream(project.resolve("settings.properties"))) {
            settings.load(input);
        }
        application = project.resolve(setting("app.path")).normalize();
        if (!Files.isRegularFile(application)) {
            throw new IOException("Application not found: " + application
                    + ". Check app.path in settings.properties.");
        }
    }

    String setting(String name) {
        return System.getProperty(name, settings.getProperty(name));
    }

    int number(String name) {
        int value = Integer.parseInt(setting(name));
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be a positive whole number.");
        }
        return value;
    }

    Result run(String... arguments) throws Exception {
        return runScript(application, number("process.timeout.seconds") * 1000L, arguments);
    }

    Result runScript(Path script, long timeoutMs, String... arguments) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(setting("python.executable"));
        command.add("-u");
        command.add(script.toAbsolutePath().toString());
        command.addAll(Arrays.asList(arguments));

        // A file captures both streams without filling a pipe and deadlocking.
        Path outputFile = Files.createTempFile("mythermo-output-", ".txt");
        Process process = null;
        long started = System.nanoTime();
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(script.toAbsolutePath().getParent().toFile());
            builder.redirectErrorStream(true);
            builder.redirectOutput(outputFile.toFile());
            builder.environment().put("PYTHONIOENCODING", "utf-8");
            builder.environment().put("PYTHONDONTWRITEBYTECODE", "1");
            try {
                process = builder.start();
            } catch (IOException error) {
                throw new IOException("Cannot start Python. Set python.executable in "
                        + "settings.properties to python, py, python3, or its full path.", error);
            }
            // This application uses command arguments, so close unused standard input.
            process.getOutputStream().close();
            if (!process.waitFor(timeoutMs, TimeUnit.MILLISECONDS)) {
                throw new IOException("Command timed out after " + timeoutMs + " ms: " + command);
            }
            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
            String output = Files.readString(outputFile, StandardCharsets.UTF_8);
            System.out.printf("command=%s | exit=%d | elapsed=%d ms%n",
                    Arrays.toString(arguments), process.exitValue(), elapsedMs);
            System.out.println(output.length() > 4000
                    ? output.substring(0, 4000) + "\n[log shortened; full output was checked]"
                    : output.strip());
            return new Result(process.exitValue(), output, elapsedMs);
        } finally {
            try {
                if (process != null && process.isAlive()) {
                    process.destroyForcibly();
                    if (!process.waitFor(2, TimeUnit.SECONDS)) {
                        throw new IOException("Python did not stop after forced termination.");
                    }
                }
            } finally {
                try {
                    Files.deleteIfExists(outputFile);
                } catch (IOException cleanupError) {
                    // Windows may briefly keep a redirected file locked after termination.
                    // Preserve the actual timeout/error and retry cleanup when Java exits.
                    outputFile.toFile().deleteOnExit();
                }
            }
        }
    }

    record Result(int exitCode, String output, long elapsedMs) { }
}
