# Verification results

Verified on December 10, 2026, America/Los_Angeles (PST).

## Java non-functional suite

Final command, from `tests-process-builder`:

```powershell
.\run-tests.cmd -B -ntp
```

`-B -ntp` only makes Maven's output easier to save. The normal command is `.\run-tests.cmd`.

| Group | Passed | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|
| Editable usability cases | 20 | 0 | 0 | 0 |
| Help consistency, response time, repeatability, recovery | 4 | 0 | 0 | 0 |
| Runner safety checks | 3 | 0 | 0 | 0 |
| Total | 27 | 0 | 0 | 0 |

- Final run finished at 2:01:14 PM PST with `BUILD SUCCESS`.
- Maven build duration: 8.223 seconds, including the Java suite.
- Default-command timing: 10 measured samples after one warm-up.
- Mean response: 55.2 ms; maximum: 57 ms; local target: 2,000 ms per sample.
- Each measured invocation includes launching Python. These results apply to this machine and run.
- The timeout fixture was terminated and its PID was checked to confirm it was no longer alive.

Evidence: [run-002 console log](../reports-process-builder/run-002/java-tests.txt) and [JUnit XML reports](../reports-process-builder/run-002/junit).

### First run and correction

The first Java run had 26 passes and one harness failure. All 24 MyThermo checks passed. On Windows, deletion of a redirected temporary output file could fail just after a timed-out process was forcibly stopped. That cleanup error masked the timeout error expected by the harness test.

The runner now schedules deletion at JVM exit if immediate file deletion fails, preserving the original error. The full suite then passed, including the check that the hung Python process was stopped. The Python application was not changed.

Evidence: [run-001 console log](../reports-process-builder/run-001/java-tests.txt). This is development evidence, not the final result.

## Existing Python regression suite

The original `tests/test_thermo.py` was run separately against the original `application/MyThermo.py`, using Pytest 9.2.0 in a temporary local virtual environment.

```text
python -m pytest tests/test_thermo.py -q -p no:cacheprovider --junitxml=reports-process-builder/run-001/python-regression.xml
```

Result: **63 passed in 2.14 seconds**. No failures, errors, or skipped tests were reported. Pytest is needed only for this separate regression check, not for the Java lab.

Evidence: [console log](../reports-process-builder/run-001/python-regression.txt) and [XML](../reports-process-builder/run-001/python-regression.xml).

## Environment and source preservation

| Item | Verified value |
|---|---|
| Operating system | Windows |
| Java | Eclipse Temurin OpenJDK 17.0.18 |
| Python | 3.13.5 |
| Maven | 3.9.9, through Apache Maven Wrapper 3.3.2 |
| JUnit | 4.13.2 |
| Surefire | 3.5.2 |
| Original source commit | `2d4868e95ac6b67d45a822535166c01b387b3751` |

The SHA-256 hash was identical for the original application, working ProcessBuilder copy, and archive copy:

```text
8139553dd47683a9c5f35d6de1a4ca2d0387b8ad997fea594afcf7342fded1d7
```

Git review confirmed that the lab only adds new paths. No previously tracked files were edited or deleted. Downloaded dependencies and compiled classes are ignored; they are not part of the submitted source.

## Remaining observations

The unchanged application prints `1900-01-01` when confirming scheduled times. Help could explain limits and HH:MM more clearly. These are documented usability observations; this lab does not claim to have fixed them or completed human usability testing.

No CPU/memory benchmark, concurrent load test, physical thermostat test, or cross-process persistence test was performed. See [the test plan](TEST-PLAN.md) for the full scope.
