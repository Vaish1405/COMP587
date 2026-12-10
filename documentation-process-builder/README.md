# Run the ProcessBuilder tests

## 1. Get the project

Clone or download `Vaish1405/COMP587` from GitHub. If you download a ZIP, extract it first. Keep the folders together: the Java project expects the application one folder above it.

## 2. Check Java and Python

In an IDE terminal or PowerShell, run:

```powershell
java -version
javac -version
python --version
```

You need a JDK version 17 or newer and Python 3. This computer was verified with Java 17 and Python 3.13.5. The thermostat uses only Python's standard library. You do not need Pytest or `pip install` to run the Java suite.

If `python` is unavailable but `py --version` works, change this line in `tests-process-builder/settings.properties`:

```properties
python.executable=py
```

For a full path, use forward slashes without quotes, even if there are spaces:

```properties
python.executable=C:/Users/Owner/AppData/Local/Programs/Python/Python313/python.exe
```

On macOS/Linux, the executable is often `python3`.

## 3. Run on Windows

Open a terminal in `tests-process-builder` and run:

```powershell
.\run-tests.cmd
```

This uses the included Apache Maven wrapper, downloads pinned dependencies on the first run, compiles the Java tests, and runs JUnit. Its cache stays in the ignored `.maven-cache` folder. A separate Maven installation is unnecessary.

Look for `Tests run: 27, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`. More tests will be counted if you add cases.

Current reports are in `tests-process-builder/target/surefire-reports`. Text files show test counts and failures; XML files also contain the commands, application output, and timings. These generated reports are replaced by later runs. Saved successful Java verification evidence is in `reports-process-builder/run-002`; the first run and separate Python regression check are in `run-001`.

To run one group:

```powershell
.\run-tests.cmd -Dtest=UsabilityTest
.\run-tests.cmd -Dtest=NonFunctionalTest
```

On macOS/Linux, from the same folder:

```bash
sh ./mvnw test
```

The Windows launcher was tested on this computer. The macOS/Linux command is provided for portability and was not executed here.

## 4. Open in an IDE

### IntelliJ IDEA

1. Choose **Open**, then select `tests-process-builder/pom.xml` and open it as a project.
2. Set the project SDK to JDK 17 or newer and let Maven finish importing.
3. Run the Maven **test** goal, or right-click a Java test class and choose **Run**.

### Eclipse

1. Choose **File > Import > Maven > Existing Maven Projects**.
2. Select `tests-process-builder`, select its `pom.xml`, and finish the import.
3. Use JDK 17 or newer. Right-click the project and choose **Run As > Maven test**.

### VS Code

1. Open the `tests-process-builder` folder.
2. Run `.\run-tests.cmd` in its integrated terminal. No Java extension is needed for this command.
3. If the Extension Pack for Java is installed, you can also use the Testing panel or the Run Test links above methods.

The Maven command was verified here. Exact menu wording can vary by IDE version. If an IDE-only test launch cannot locate the settings file, set its working directory to `tests-process-builder`.

## 5. Add a case without writing Python

Open `tests-process-builder/cli-cases.txt`. Each non-comment line has five fields:

```text
ID | description | arguments | expected exit code | expected text
```

Example:

```text
NF-U22 | Too-high maximum explains the limits | -rmax 79 | 2 | error:;Range must be between 62 and 78
```

- Give each case a unique ID.
- Copy the arguments you would type after `MyThermo.py`.
- Use `0` for success or `2` for this application's rejected input.
- Separate required text fragments with `;`. All fragments must appear; matching ignores case.
- Leave the arguments field empty to test the default command.
- Keep the five fields separated by `|`. Avoid `|` and `;` inside the expected fragments.
- Arguments are split on spaces. Quoted values and values containing spaces are not supported by this small case-file format. The current thermostat arguments do not need them. Executable and application paths with spaces are supported by the Java runner.

Save the file and run the same command again. A failed assertion tells you the case ID, missing text or incorrect exit code, and actual output. Do not change expected text just to turn a real defect green; record the difference first.

## 6. Settings and troubleshooting

`settings.properties` contains the application path, Python executable, 10-second hang guard, 2,000 ms response target, sample count, and repeat count. Counts and limits must be positive whole numbers. The response target is a proposed local lab criterion, not a supplied course requirement.

| Message or symptom | What to do |
|---|---|
| Java or javac not found | Install a JDK 17+ and reopen the terminal; set the IDE SDK. |
| JAVA_HOME points to an invalid directory | Point JAVA_HOME to the JDK folder, not its `bin` folder. |
| Cannot start Python | Set `python.executable` as shown above; avoid the Windows Store alias. |
| Application not found | Extract/clone the whole project, keep the folders together, and check `app.path`. |
| First-run download fails | Check internet access and your Maven/proxy settings, then retry. |
| NF-P01 exceeds 2,000 ms | Read the measured time and note machine load. Agree on a suitable limit before changing it. |
| Wrong number of case columns | Check the failing line number and its four `|` separators. |

Use [the test plan](TEST-PLAN.md) to explain the scope and [the results](RESULTS.md) for the verified outcome and limitations.
