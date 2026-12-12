# MyThermo | Final ProcessBuilder verification report

**COMP 587: Software Verification & Validation**
**Presenters:** Tigran and Vaishnavi
**Scope:** Java ProcessBuilder / JUnit 

## Executive summary

The final macOS execution reported **OK (25 tests)** in **11.958 seconds**: 11 functional CLI conformance checks and 14 non-functional tests (8 response-time, 1 resource, 5 reliability). 

| Metric | Final recorded result |
| --- | --- |
| JUnit methods | 25 |
| Functional | 11 passed |
| Non-functional | 14 passed |
| Failed / skipped / unmet assumptions (reported macOS run) | 0 / 0 / 0 |
| Response-time trials within 2 s | 80/80 |
| Response-time range | 36.6–76.6 ms |
| Average child CPU time (10 schedules) | 30.9 ms |
| Peak child RSS | 17,596,416 bytes (16.78 MiB) |
| Human usability | Pending |

## 1. Scope and requirements

US4 (clear commands and outputs, `?` help, documentation), US5 (response within 2 seconds, minimal CPU/memory), and US6 (consistent execution and single-user settings, graceful errors, documented exit key). 

## 2. Framework and execution method

`application-process-builder/MyThermo.py` is the maintained target. `tests-process-builder/ApplicationRunner.java` constructs a command list using a configurable Python executable (python3 on macOS/Linux), starts the external process, merges stdout/stderr, reads output on a daemon thread, applies a 10-second protective timeout, bounds reader cleanup, and returns output, exit code, elapsed nanoseconds and timeout status. Timing starts before process launch and ends after bounded output collection. Temporary JSON state isolates tests; shared temporary state within a workload permits persistence checks. JUnit 4.13.2 assertions evaluate outcomes. The resource suite launches a separate Python monitoring helper via ProcessBuilder. No Python internal methods are imported by Java.

## 3. Functional CLI tests (11)

Each original message test checks the expected exit code and absence of timeout through `runApp`; F11 uses direct runner calls. Results below are inferred from the successful aggregate JUnit report and source assertions, not individual captured transcripts. Exit 2 is an expected rejection, not a failed test.

| ID | Java method | Input | Exit | Expected/observed assertion | Requirement | Result |
| --- | --- | --- | --- | --- | --- | --- |
| F01 | `testHelpMessage` | `--help` | 0 | Title, -tmpr and --reset appear | US4-AC2 (support) | PASS |
| F02 | `testInvalidInputResponse` | `-invalidarg` | 2 | unrecognized arguments; -invalidarg | US4-AC1; US6-AC2 | PASS |
| F03 | `testMissingStartTimeMessage` | `-tmpr 70` | 2 | Start time is required; HH:MM | US2-AC5; US4-AC1 | PASS |
| F04 | `testInvalidTimeMessage` | `-tmpr 70 -tstart 25:00` | 2 | Invalid time format; HH:MM | US2-AC4/5 | PASS |
| F05 | `testInvalidTemperatureMessage` | `-tmpr 80 -tstart 08:00` | 2 | Temperature must be between 62 and 78 | US2-AC5 | PASS |
| F06 | `testRangeConfirmation` | `-rmin 65 -rmax 75` | 0 | Range 65 - 75 is set | US1-AC4 | PASS |
| F07 | `testScheduleGivesCancellationGuidance` | `-tmpr 70 -tstart 08:00` | 0 | temperature is set to 70; 08:00; To cancel; --reset | US2-AC3 | PASS |
| F08 | `testResetConfirmation` | `--reset` | 0 | reset to defaults 69, 73 | US3-AC3 | PASS |
| F09 | `testQuestionMarkHelpAndDescriptions` | `?` | 0 | Range/schedule/reset/show options and descriptions; interactive mode and Ctrl+C | US4-AC2; US6-AC3 | PASS |
| F10 | `testScheduledOutputIsHHMMNotDate` | `-tmpr 70 -tstart 08:00 -tend 09:30` | 0 | 08:00 till 09:30; no 1900-01-01 | US4-AC1 | PASS |
| F11 | `testDocumentedExamplesAndPersistence` | `range → --show → schedule → --show` | 0* | Current range: 65 - 75; Current scheduled temperature: 70 starting 08:00 | US4-AC3; US6-AC1 | PASS |

*F11 checks exit 0 for range, first show and schedule; final show is checked by exact output, not a separate exit-code assertion. F09 checks the listed options and descriptions in source, but does not explicitly assert every alias token (e.g. `-h`, `--help`, `--interactive`).

## 4. Performance tests (8 methods, 80 executions)

Each scenario runs ten times. Every individual invocation must complete in at most 2,000 ms and return the expected exit code without timing out. The 10-second protective timeout is separate. Fresh temporary state is used per invocation. The final report provides the following actual measurements (milliseconds).

| ID | Method / command | Expected exit | Min | Max | Mean | Over 2 s | Result |
| --- | --- | --- | --- | --- | --- | --- | --- |
| P01 | `defaultExecution` / `(no arguments)` | 0 | 36.6 | 76.6 | 42.7 | 0 | PASS (10/10) |
| P02 | `setRange` / `-rmin 65 -rmax 75` | 0 | 36.8 | 45.8 | 39.5 | 0 | PASS (10/10) |
| P03 | `setSchedule` / `-tmpr 70 -tstart 08:00` | 0 | 37.0 | 42.3 | 39.1 | 0 | PASS (10/10) |
| P04 | `reset` / `--reset` | 0 | 37.3 | 73.8 | 43.0 | 0 | PASS (10/10) |
| P05 | `help` / `?` | 0 | 37.6 | 48.0 | 39.4 | 0 | PASS (10/10) |
| P06 | `unknownArgument` / `-unknown` | 2 | 36.9 | 48.1 | 39.5 | 0 | PASS (10/10) |
| P07 | `invalidTemperature` / `-tmpr 80 -tstart 08:00` | 2 | 37.5 | 42.2 | 38.9 | 0 | PASS (10/10) |
| P08 | `invalidTime` / `-tmpr 70 -tstart 25:00` | 2 | 37.9 | 40.5 | 38.7 | 0 | PASS (10/10) |

### Raw timing samples (ms)

| ID | Ten recorded samples |
| --- | --- |
| P01 | 41.9, 40.7, 44.0, 37.6, 37.1, 36.6, 38.4, 36.9, 37.4, 76.6 |
| P02 | 37.3, 37.7, 45.8, 36.8, 37.2, 43.0, 37.1, 38.1, 43.6, 37.9 |
| P03 | 40.2, 37.7, 37.5, 41.1, 37.9, 42.3, 37.0, 41.9, 37.2, 37.8 |
| P04 | 39.2, 38.3, 39.4, 73.8, 40.3, 37.7, 38.3, 37.3, 47.8, 37.4 |
| P05 | 38.2, 39.3, 37.6, 37.6, 48.0, 38.2, 40.0, 38.5, 38.3, 38.3 |
| P06 | 38.6, 38.7, 38.2, 38.3, 38.6, 38.5, 36.9, 40.4, 38.3, 48.1 |
| P07 | 38.9, 38.3, 38.5, 40.1, 38.9, 38.0, 37.7, 37.5, 38.3, 42.2 |
| P08 | 40.5, 38.4, 38.8, 38.5, 38.8, 38.2, 38.5, 38.8, 39.0, 37.9 |

The maximum of 76.6 ms is 3.83% of the permitted 2,000 ms. This verifies the response-time criterion for the sampled macOS workloads, not all possible machines or loads.

## 5. Resource utilization (R01)

`recordChildCpuAndPeakMemoryAcrossRepeatedCommands` launches `resource_monitor.py`, which starts MyThermo with `-tmpr 70 -tstart 08:00` ten times in isolated temporary state. Each fresh monitor obtains child user + system CPU time via POSIX `getrusage(RUSAGE_CHILDREN)` and peak RSS (bytes on macOS; KiB converted to bytes on Linux). Java checks both child and monitor exit status 0, ten measurements, no monitor timeout and peak RSS below the project-defined 64 MiB budget.

| Metric | Corrected final run |
| --- | --- |
| Executions | 10 |
| Total child CPU | 0.3094 s |
| Average child CPU | 0.0309 s |
| Peak RSS (maximum across runs) | 17,596,416 bytes / 16.78 MiB |
| Project memory budget | <64 MiB |
| Result | PASS |

CPU time is not CPU percentage. No instructor CPU or memory threshold exists; the 64 MiB budget is project-defined. The test measures resource usage and verifies that budget, not optimal efficiency. Windows lacks this POSIX monitor and R01 is an unmet assumption there. Linux is supported by the implementation but no completed Linux run is supplied.

## 6. Reliability tests (5 methods)

The repetition count of 20 is a project-defined smoke workload, not a statistical guarantee. State is retrieved using `--show` in new processes. Counts below are from the final report or inferred from successful loop assertions where no separate counter is printed.

| ID | Method | Workload | Observed result | Status |
| --- | --- | --- | --- | --- |
| L01 | `repeatedValidCommandsAreConsistent` | 20 range commands; retrieve final state | 20 successful, zero unexpected exits/timeouts; range 65–75 | PASS |
| L02 | `repeatedInvalidCommandsAreGraceful` | 20 invalid temperature commands | 20 expected rejections; zero unexpected outcomes/timeouts | PASS |
| L03 | `errorRecoveryAndMixedWorkload` | 20 pairs: -bad then valid schedule; --show after each | 40 primary commands; 20 recoveries and 20 matching state checks; zero reported failures/timeouts | PASS |
| L04 | `savedSettingsSurviveAndInvalidInputDoesNotCorruptThem` | Set range; show; reject 80–81; show; set bounded schedule; show | Range preserved after rejection; schedule 70, 08:00–09:30 retrieved | PASS |
| L05 | `resetClearsScheduleRepeatedly` | 20 cycles: set schedule, show, reset, show | All 20 cycles returned expected schedule then default range 69–73 | PASS |

The mixed workload reports 40 primary commands plus 20 state retrievals; reset cycles include four invocations each. These repetitions are not additional JUnit methods. The invalid-workload `crashes` counter represents unexpected outcomes, not a dedicated OS crash detector. State checks verify the displayed active configuration; they do not independently inspect every JSON field. The application persists local single-user settings, not multi-user state or continuous physical temperature control.

## 7. Manual evidence and usability

### M01 — Graceful exit (US6-AC3)

User-provided native macOS transcript from an earlier interactive version:

```
$ python3 application-process-builder/MyThermo.py --interactive
Interactive MyThermo. Enter a normal command (for example: -rmin 65 -rmax 75). Press Ctrl+C to exit.
mythermo> ^C
MyThermo exited.
$ echo $?
0
```

Observed: documented key recognized, confirmation printed, terminal regained control, exit code 0. **PASS on earlier version**. The final source handles Ctrl+C at the input prompt and documents it; a repeat against the corrected version including state preservation is not recorded. Do not present this as a final-version manual execution.

## 8. Execution history and corrections

| Evidence | Result | Interpretation |
| --- | --- | --- |
| reports-baseline.txt | 8 tests, 8 failures | Hard-coded `python` could not launch on macOS; setup failure, not eight application defects |
| reports-final.txt | OK (25 tests), 9.757 s | Expanded suite; 80 timing trials passed; CPU average 20 ms; RSS unavailable, resource assumption unmet |
| Native resource rerun (chat) | OK (1 test), 0.623 s | 10 schedules, CPU total 0.270 s, average 27 ms, peak RSS 18,399,232 bytes (17.55 MiB) |
| Manual exit (chat) | Exit code 0 | Earlier interactive implementation verified |
| reports-final-corrected.txt | OK (25 tests), 11.958 s | Final macOS run, 25 passed as reported; resource measurement completed |

Corrections documented in the README: platform Python selection; question-mark help; readable time formatting; cancellation; persistent JSON state and `--show`; non-destructive default viewing; interactive command execution and Ctrl+C; bounded output reader; child CPU/RSS monitor; isolated state cleanup; calculated reliability counters and retrieved-state assertions. These are changes between recorded stages, not a claim that each change had an individual baseline run.

## 9. Requirements traceability

| Acceptance criterion | Evidence | Status |
| --- | --- | --- |
| US4-AC1 clear commands/outputs | F02–F08, F10; human study M02 | Automated conformance passed; human evaluation pending |
| US4-AC2 ? help | F09, help implementation | Verified for tested help content |
| US4-AC3 documentation | README, F11 | Core examples documented and sampled |
| US5-AC1 response within 2 s | P01–P08 | 80/80 passed |
| US5-AC2 CPU/memory | R01 | Both measured; project memory budget passed; optimal efficiency not established |
| US6-AC1 consistency/settings | L01, L03–L05, F11 | Verified for tested workloads |
| US6-AC2 graceful errors | L02–L04, F02–F05 | Verified for tested inputs |
| US6-AC3 exit | M01, F09, README | Earlier manual pass; final-version repeat pending |

## 10. Reproduce and share

From the repository root on macOS/Linux (JDK 17+ recommended, Python 3, bundled JUnit/Hamcrest):

```bash
cd tests-process-builder
chmod +x run-tests.sh
./run-tests.sh all
./run-tests.sh functional
./run-tests.sh performance
./run-tests.sh resource
./run-tests.sh reliability
```

On Windows use `run-tests.cmd all` (resource measurement is not verified there). Set `MYTHERMO_PYTHON` if needed. For a fresh manual exit test, from repository root:

```bash
state_dir=$(mktemp -d)
export MYTHERMO_STATE_FILE="$state_dir/state.json"
python3 application-process-builder/MyThermo.py --interactive
# Enter range, --show, invalid command, --show; press Ctrl+C.
echo $?
python3 application-process-builder/MyThermo.py --show
rm -rf "$state_dir"
unset MYTHERMO_STATE_FILE
```

## Conclusion

The final macOS report demonstrates 25 successful automated JUnit methods, including 14 dedicated non-functional methods. The measured response times satisfy the explicit two-second requirement, resource consumption is quantified, and repeated workloads demonstrate consistency and recovery. Human usability and a final-version interactive exit repeat remain separate manual evidence items. This is a scoped verification result, not proof that the entire application is defect-free.
