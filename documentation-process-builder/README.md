# Simple ProcessBuilder tests

`tests-process-builder/MyThermoCLITest.java` is the only Java test class. Its eight JUnit tests check help, invalid input, missing start time, invalid time, temperature limits, range confirmation, cancellation guidance, and reset confirmation.

Java uses ProcessBuilder to run the Python application and checks its output. `application-process-builder/MyThermo.py` is an unchanged copy of the original application.

## Run on this Windows computer

Java and Python are already installed. Open a terminal in `tests-process-builder` and run:

```powershell
.\run-tests.cmd
```

Expected result: `OK (8 tests)`.

The script only compiles the Java file and runs JUnit. The two JAR files in `lib` are JUnit 4.13.2 and its Hamcrest 1.3 dependency. No Maven or dependency downloads are needed.

## Run in an IDE

1. Open or create a plain Java project using JDK 17 or newer.
2. Add `MyThermoCLITest.java` as a source file and add both `tests-process-builder/lib` JAR files to the project's libraries/classpath.
3. Set the test run's working directory to `tests-process-builder`, so the relative Python path works.
4. Right-click `MyThermoCLITest.java` and run it as a JUnit test.

If Python is not found, change the `PYTHON` value near the top of the Java file to `py`, `python3`, or your Python executable's full path.

To add a test, copy a short `@Test` method, change the arguments passed to `runApp`, and check the expected message. Exit code `0` means success; this application's input errors use `2`.
