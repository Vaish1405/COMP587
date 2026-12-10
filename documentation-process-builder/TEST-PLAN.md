# Non-functional test plan

## Purpose

Automate a user's interaction with MyThermo from Java using ProcessBuilder and JUnit. The tester needs to understand commands and expected feedback, not Python implementation details.

The course example is guidance for the approach. Its placeholder path and exact error wording are not requirements for this repository. MyThermo uses Python argparse, which reports invalid options on standard error with exit code 2. The runner therefore captures both standard output and standard error and checks the exit code as well as the message.

## Scope and criteria

| IDs | Checks | Pass criterion |
|---|---|---|
| NF-U01–U02 | Long and short help | Describes the tool and available options; exits successfully |
| NF-U03–U11, U17–U20 | Invalid or incomplete input | Identifies the problem, gives relevant guidance/usage, exits 2, and avoids a Python traceback |
| NF-U12–U16 | Defaults, range, schedule, cancellation guidance, reset | Confirms relevant values and includes reset/cancellation guidance where applicable |
| NF-U21 | Help consistency | `-h` and `--help` have identical output and successful exit codes |
| NF-P01 | Response time | Each of 10 default-command samples completes within 2,000 ms after one warm-up |
| NF-R01 | Repeatability | Help, valid range, and invalid option each return consistent output and exit status across a baseline plus 10 repetitions |
| NF-R02 | Recovery between invocations | A valid scheduled-temperature command succeeds after invalid-time input, repeated 10 times |
| H01–H03 | Harness checks | Captures stderr and exit status from a path with spaces, kills a hung child, and handles output larger than a pipe buffer |

There are 24 MyThermo checks (21 usability, one response-time, two reliability) and three harness checks: 27 JUnit tests total. Some JUnit tests start many Python processes. Individual commands, outputs, and elapsed times are logged.

The 2,000 ms target, 10 timing samples, and 10 reliability repetitions are local lab choices. Confirm them with the instructor if a formal acceptance threshold is required. Assertions about message content are automated usability indicators; they do not replace observing people use the utility.

## How it runs

1. Load the Python location, application path, and limits from `settings.properties`.
2. Load usability scenarios from `cli-cases.txt`.
3. Pass each command argument separately to `ProcessBuilder`; no shell command is assembled.
4. Close unused standard input and merge stderr/stdout into a temporary output file to avoid pipe blocking.
5. Wait for the configured timeout; forcibly stop a hung Python process and fail the test.
6. Check the exit code, required feedback, and absence of a traceback.
7. Publish JUnit/Surefire reports. Save a separate evidence folder for a milestone run.

Timing starts immediately before process creation and stops when the process exits. It includes Python startup and CLI execution plus a little Java launch overhead; it excludes Maven download, Java compilation, warm-up, and reading the captured output file. Sequential repeatability is checked in fresh processes. No cross-process thermostat state is assumed.

## Limits and manual follow-up

- Automated feedback checks do not prove that a first-time user finds the utility intuitive. A simple manual exercise is to ask a classmate to find help, set a range, correct an invalid time, and explain how to reset, then record their observations.
- Scheduled confirmations currently show `1900-01-01` along with the time. This is a usability observation for a future change, not a fixed defect in this lab.
- The help text does not state every limit or explain HH:MM, although validation errors provide that guidance. Consider improving help in a later approved application revision.
- `--reset` confirms defaults in a fresh process. This suite does not prove cancellation of a setting in another process; the application does not persist settings between invocations.
- Continuous thermostat operation, physical hardware, concurrent load, CPU/memory use, and long-running stability are outside this suite.
- Only Windows, Java 17, and Python 3.13.5 were executed here. Portability is not established by providing a shell script.
- Existing functional regression tests remain separate. Their results should be reported separately from the Java NF suite.

## References

- [Oracle ProcessBuilder API](https://docs.oracle.com/javase/8/docs/api/java/lang/ProcessBuilder.html)
- [Oracle Process API: time-limited wait and termination](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Process.html)
- [JUnit 4 documentation](https://junit.org/junit4/) — version 4.13.2 is used to match the course's `org.junit.Test` example.
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/) — provides Maven without a separate installation.

The new runner improves the short course example by capturing stderr, checking exit status, preserving line breaks, and bounding execution time.
