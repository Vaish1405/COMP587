# MyThermo ProcessBuilder verification project

This independent COMP 587 project tests `application-process-builder/MyThermo.py` through Java `ProcessBuilder` and JUnit 4.13.2. It is a maintained ProcessBuilder-specific application copy, not an unchanged copy of an original application.

## Run

From `tests-process-builder` on macOS/Linux:

```bash
chmod +x run-tests.sh
./run-tests.sh all
./run-tests.sh functional
./run-tests.sh performance
./run-tests.sh resource
./run-tests.sh reliability
```

On Windows, use `run-tests.cmd [all|performance|resource|reliability]`. Set `MYTHERMO_PYTHON` to a Python executable if `python` is not on PATH. On macOS/Linux the default is `python3`; `-Dmythermo.python=/path/to/python` also works. No Maven download is needed: `lib/` contains JUnit 4.13.2 and Hamcrest 1.3.

`ApplicationRunner.java` starts the actual application, captures merged stdout/stderr without pipe deadlock, records end-to-end duration with `System.nanoTime()`, applies a separate 10-second protective timeout, and gives each test an isolated `MYTHERMO_STATE_FILE`.

## Command documentation

`?`, `-h`, and `--help` list the commands. Examples:

```bash
python3 application-process-builder/MyThermo.py -rmin 65 -rmax 75
python3 application-process-builder/MyThermo.py -tmpr 70 -tstart 08:00 -tend 09:30
python3 application-process-builder/MyThermo.py --show
python3 application-process-builder/MyThermo.py --reset
python3 application-process-builder/MyThermo.py --interactive
```

Ranges and scheduled temperatures must be 62–78. Times use `HH:MM`. `--reset` cancels a schedule and restores 69–73. `--show` retrieves persisted state. In interactive mode, Ctrl+C is the documented graceful exit mechanism.

## Test inventory and traceability

| IDs | Suite / classification | Requirement and expected result |
|---|---|---|
| F01–F08 | Original `MyThermoCLITest`, functional | help, malformed input, validation, range, schedule cancellation, reset |
| F09 | functional usability-supporting | `?` lists every supported option and each option's description, including Ctrl+C exit |
| F10 | functional usability-supporting | schedule prints `HH:MM`, never `1900-01-01` |
| F11 | functional usability-supporting | documented examples work; `--show` proves persistence |
| P01–P08 | `MyThermoPerformanceTest`, non-functional | default, valid range/schedule, reset, help, and three invalid commands: every one of 10 runs <=2 s |
| R01 | `MyThermoResourceTest`, non-functional | actual child CPU time and peak RSS over 10 schedules; checks child exit status and isolated state |
| L01–L05 | `MyThermoReliabilityTest`, non-functional | 20 valid, 20 invalid, 20 recovery pairs, state integrity, and 20 reset cycles |

The original eight are functional black-box conformance checks, not direct usability measurements. F09–F11 also support usability conformance; human observation is required for genuine usability evaluation. P01–P08 cover User Story 5 response time. R01 addresses its resource clause. L01–L05 cover User Story 6 consistency, graceful errors, persistence, reset, and state integrity by retrieving `--show` state. Ctrl+C is tested manually because a JUnit signal injection would be platform-dependent.

## Resource method and limits

R01 launches `resource_monitor.py` via Java ProcessBuilder. The monitor launches the actual MyThermo process and uses POSIX `resource.getrusage(RUSAGE_CHILDREN)`: `ru_maxrss` is converted from KiB to bytes on Linux and used directly as bytes on macOS. Its fresh process avoids stale samples; the Java test separately verifies both the reported child exit status and monitor exit status are zero. The final macOS run measured 0.3094 CPU seconds total (0.0309 average) and 17,596,416 bytes peak RSS across 10 schedules. On Windows R01 is an unmet JUnit assumption/skipped measurement, explicitly unverified because `resource` is POSIX-only. The 64 MiB peak-RSS check is a project-defined observation budget, not an assignment limit. CPU has no assigned numerical limit; measurements are recorded. Passing a budget is not a claim of optimal resource use.

## Usability study (pending human participants)

Do not fill this as a result until participants complete it. For each task record completion time, success (Y/N), attempts, errors, assistance (Y/N), and clarity/satisfaction (1–5): discover commands unaided; set 65–75; schedule 70 at 08:00; recover from incomplete `-tmpr`; reset; find/use Ctrl+C; complete tasks using this document. Proposed project-defined thresholds: at least 80% task success without assistance, median <=2 attempts, median clarity >=4/5. These are not instructor-mandated criteria.

## Execution status, defects, and reports

Baseline results are in `reports-baseline.txt`: 8/8 original tests could not launch because the old runner hard-coded `python` on this macOS machine. Earlier output remains preserved in `reports-final.txt`. The corrected final run is [reports-final-corrected.txt](reports-final-corrected.txt): 25 JUnit methods passed, 0 failed, 0 skipped, and 0 unmet assumptions on macOS. This status is platform-specific: on Windows R01 has one unmet JUnit assumption (not a pass or failure), so peak RSS is partially verified/unverified there. Human usability and Ctrl+C are manual, pending—not skipped JUnit tests and not claimed as passed.

Corrections: configurable platform Python selection; `?` help; readable stored times; accurate cancellation; persistent isolated JSON state with `--show`; non-destructive default viewing; meaningful interactive commands and Ctrl+C exit; bounded output-reader cleanup; child CPU/RSS monitoring; actual reliability counters; and state retrieval assertions. Every automatic test state file is in a temporary directory and removed after its test; timed-out processes are forcibly cleaned up only after the protective timeout.

## Exact remaining manual verification

1. From `tests-process-builder`, run `MYTHERMO_STATE_FILE="$(mktemp -d)/state.json" python3 ../application-process-builder/MyThermo.py --interactive`.
2. At `mythermo>`, enter `-rmin 65 -rmax 75`, then `--show`; confirm the range is displayed. Enter `-tmpr 70 -tstart 08:00 -tend 09:30`, then `--show`; confirm the complete schedule is displayed. Enter `-tmpr 80 -tstart 08:00`; confirm an error is printed and then enter `--show` to confirm the schedule remains unchanged.
3. Press Ctrl+C while at the prompt. Confirm `MyThermo exited.` appears, the process returns normally, and the selected state file still contains the last valid schedule. Remove the temporary directory after inspection.
4. Conduct the pending human usability study with real participants: give each person the seven tasks in the Usability study section without assistance, record time/success/attempts/errors/assistance/rating, then compare only the collected data with the stated project-defined thresholds.

Known limitations: settings intentionally persist only in the selected local JSON file and are single-user; Windows child resource peak RSS is unverified; Ctrl+C needs the stated manual confirmation; human usability testing remains pending.

## Resource Utilization Verification

The resource utilization test was independently executed in the native macOS terminal to overcome the measurement restrictions encountered in the Codex sandbox.

| Metric | Measured Result |
|---|---:|
| Schedule executions | 10 |
| Total CPU time | 0.270 seconds |
| Average CPU time | 0.027 seconds |
| Peak resident memory | 18,399,232 bytes |
| Peak resident memory (MiB) | 17.55 MiB |
| Test execution duration | 0.623 seconds |
| JUnit result | OK (1 test) |

Both CPU consumption and peak resident memory were successfully measured.

The previous peak memory verification limitation has been resolved by executing the resource test outside the restricted sandbox environment.

The measured resource consumption is modest for the tested workload. However, the assignment does not specify numerical resource utilization thresholds, so these measurements establish an empirical baseline rather than prove optimal resource efficiency.
