# MyThermo | Functional Regression Testing

**Course:** COMP 587 Software Verification and Validation  
**Phase:** 1 of 3 (functional regression testing)  
**Status:** Planning; no tests executed or application fixes recorded.

## 1. Objective

Develop a repeatable Pytest regression suite for the supplied MyThermo Python command-line thermostat. Establish a baseline using the unchanged application, identify defects against the acceptance criteria, correct one defect per revision, and rerun the complete suite after each correction. Preserve evidence for the final presentation.

## 2. Scope and requirements

The course Task Description is the primary requirements source. The Manual Test Case Example supplies additional detail for missing start time. The supplied Python Script is the system under test, not the source of expected behavior.

| ID | Functional acceptance criterion |
|---|---|
| US1-AC1 | Accept `-rmin` and `-rmax`. |
| US1-AC2 | Default range is 69–73 when values are absent. |
| US1-AC3 | Validate range endpoints between 62 and 78 inclusive. |
| US1-AC4 | Confirm successful range setting with the specified range message. |
| US1-AC5 | Provide informative errors for invalid input. |
| US2-AC1 | Accept `-tmpr`, `-tstart`, and optional `-tend`. |
| US2-AC2 | Clear range settings when a specific temperature is set; maintain temperature for the specified period. |
| US2-AC3 | Confirm the setting and include a cancellation option. |
| US2-AC4 | Recognize and validate HH:MM times. |
| US2-AC5 | Provide clear errors for invalid time or temperature input. |
| US3-AC1 | Accept a reset command (`--reset` in supplied script). |
| US3-AC2 | Restore range 69–73 and clear specific temperature and time settings. |
| US3-AC3 | Confirm reset. |

Usability, performance, reliability, CPU/memory measurement, persistent settings across invocations, `?` help, and exit-key testing are deferred to Phase 2. Actual time-based temperature maintenance (US2-AC2) remains in functional scope but requires an observable behavior and clock/simulation design to verify fully.

## 3. Proposed project layout

```text
MyThermoProject/
├── application/
│   └── MyThermo.py
├── tests/
│   └── test_mythermo.py
├── reports/
│   ├── run_000_baseline.txt
│   ├── run_000_baseline.xml
│   └── ...
├── README.md
└── requirements.txt
```

Use the existing application directory and exact filename if different. Git is recommended for preserving the original application and every subsequent revision. If Git is unavailable, keep separate versioned copies outside the import/test discovery path.

## 4. Test design

Use equivalence partitioning, boundary value analysis, state verification, and CLI input/output verification. VEC = valid equivalence class; IEC = invalid equivalence class; BVA = boundary value analysis. Each row below is a planned scenario, not an executed result. Parameterized rows may produce multiple collected tests. All tests must be independent and repeatable.

### User Story 1: Temperature range

| Test ID | Requirement | Scenario / input | Expected result | Level |
|---|---|---|---|---|
| F01 | US1-AC2 | New thermostat | rmin=69, rmax=73 | Unit |
| F02 | US1-AC2 | CLI with no arguments | Default range is applied; exact CLI feedback unspecified | CLI / clarify observability |
| F03 | US1-AC1,4 | 65,75 (VEC) | Success; `Range 65 - 75 is set till you decide to reset` | CLI |
| F04 | US1-AC1 | Set range 65,75 | Both values stored | Unit |
| F05 | US1-AC3 | 62,73; 69,78; 62,78 (BVA) | Accepted | CLI |
| F06 | US1-AC3,5 | 61,75; 65,79 (IEC/BVA) | Rejected with informative range error | CLI |
| F07 | US1-AC3,5 | 79,75; 65,61 (IEC/BVA) | Rejected with informative range error | CLI |
| F08 | US1-AC5 | Noninteger minimum or maximum | Rejected with informative error | CLI |
| F09 | US1-AC2 | Only minimum 65; only maximum 75 | Missing endpoint uses corresponding default (assumption A1) | CLI |
| F10 | US1-AC3 | 75,65 | Reject reversed range (assumption A2) | CLI |
| F11 | US1-AC3 | 70,70 | Accept equal endpoints (assumption A3) | CLI |

### User Story 2: Specific temperature and time

| Test ID | Requirement | Scenario / input | Expected result | Level |
|---|---|---|---|---|
| F12 | US2-AC1,3 | 70,08:00,18:00 | Success; confirmation identifies temperature and period | CLI |
| F13 | US2-AC1 | 70,08:00, no end | Accepted | CLI |
| F14 | US2-AC2 | Set temperature with valid times | Temperature and times stored; rmin/rmax are None | Unit |
| F15 | US2-AC2 | Set temperature without end | End is None; range cleared | Unit |
| F16 | US2-AC1,5 | `-tmpr 70` without start | Reject; explain missing start and HH:MM correction as in manual example | CLI |
| F17 | US2-AC4,5 | Start 25:00; 08:60; abc | Reject; explain valid format | CLI |
| F18 | US2-AC4,5 | End 25:00; 18:99; abc | Reject; explain valid format | CLI |
| F19 | US2-AC4 | Start 00:00; 23:59 (BVA) | Accepted | CLI |
| F20 | US2-AC4 | Start 8:0; end 8:0 | Reject non-HH:MM representation if strict formatting is required (A4) | CLI |
| F21 | US2-AC5 | Temperature abc | Reject with clear error | CLI |
| F22 | US2-AC5 | Temperature 61; 79 | Reject if specific temperatures share the 62–78 range (A5) | CLI |
| F23 | US2-AC5 | Temperature 62; 78 | Accept if A5 is confirmed | CLI |
| F24 | US2-AC3 | Valid setting | Confirmation includes cancellation option | CLI |
| F25 | US2-AC2 | Before, during, and after scheduled period | Temperature maintained during specified period | Blocked: no observable simulation/clock interface specified |

### User Story 3: Reset

| Test ID | Requirement | Scenario / input | Expected result | Level |
|---|---|---|---|---|
| F26 | US3-AC1,3 | CLI `--reset` | Success; confirmation of default values | CLI |
| F27 | US3-AC2 | Set range then reset same object | rmin=69, rmax=73 | Unit |
| F28 | US3-AC2 | Set specific temperature and times then reset same object | Default range restored; tmpr, tstart, tend all None | Unit |
| F29 | US3-AC2 | Reset twice | Default state unchanged | Unit |

### Assumptions and unresolved requirements

- A1: Missing one range endpoint uses its corresponding default. The supplied implementation does this, but the requirement explicitly describes only the absence of values.
- A2: Minimum greater than maximum is invalid. Reasonable range semantics, not explicitly stated.
- A3: Equal endpoints are permitted. Not explicitly stated.
- A4: HH:MM means exactly two digits per component. Confirm strictness before treating a failure as a defect.
- A5: Specific temperature limits are 62–78. The task explicitly gives these limits for range endpoints, not specific temperatures.
- Exact confirmation wording for specific temperature and reset is not specified; verify required information rather than inventing exact strings.
- Cancellation mechanism and wording are unspecified. Verify the required option once its intended behavior is agreed.
- End time earlier than start time may mean overnight operation; do not impose a rule without clarification.
- F02 and F25 need observable behavior agreed before claiming full coverage. F01 verifies initial internal defaults but does not prove CLI behavior or scheduling.

Record assumption-dependent tests separately (e.g., an `assumption` marker). Do not classify their failures as confirmed defects until expectations are agreed. Track blocked scenarios explicitly rather than silently excluding them from coverage.

## 5. Setup and execution

From the project root, install Pytest in the active Python environment:

```bash
python -m pip install pytest
python -m pytest --version
```

Record the actual Python and Pytest versions. Add the installed Pytest version to `requirements.txt` for reproducibility. Use `sys.executable` for CLI subprocess tests, capture stdout and stderr separately, check exit status, and use a timeout to avoid hanging tests. A functional test timeout is a safety guard, not the Phase 2 performance criterion.

Before baseline: inspect the downloaded script for PDF copy/indentation problems, preserve the untouched original, and record any necessary transcription-only repair separately. Do not silently fix application logic. Verify test discovery with `python -m pytest --collect-only -q`. A collection/import error is a setup problem, not evidence that a functional requirement failed.

Create `reports/` before running. Example commands (macOS/Linux shell):

```bash
python -m pytest -v --junitxml=reports/run_000_baseline.xml > reports/run_000_baseline.txt 2>&1
```

PowerShell equivalent:

```powershell
python -m pytest -v --junitxml=reports/run_000_baseline.xml *> reports/run_000_baseline.txt
```

Use unique filenames for every subsequent execution. Record the command, date/time with timezone, application version or commit, test-suite version or commit, environment, counts and defect IDs in the execution log. The XML and text reports are raw evidence; the execution log supplies metadata and interpretation.

## 6. Controlled regression workflow

1. Preserve original application as baseline v0.0.0 (local project label).
2. Agree on test expectations and implement the full executable functional suite. Track blocked tests.
3. Execute baseline Run 000 before changing application behavior.
4. Save reports and record actual results. Separate product defects from test/environment errors and unresolved assumptions.
5. Assign defect IDs; link each to failing tests and requirements.
6. Select one confirmed defect and record the intended change.
7. Apply the smallest appropriate correction and increment application revision.
8. Rerun the entire suite, save new reports, and compare with the previous run. One defect may affect multiple tests.
9. Repeat until confirmed functional requirements pass and no new regression is present.
10. Perform final full-suite execution; document any blocked or unresolved coverage. Do not claim full validation solely from a green executable suite.

If a test itself must change, document why, version the suite, and rerun the original application with the corrected suite where feasible to maintain comparable baseline evidence.

## 7. Preliminary defect candidates (code review only)

| Candidate | Observation | Related tests | Status |
|---|---|---|---|
| C01 | Missing start-time message does not include the manual example's corrective HH:MM guidance | F16 | Unverified |
| C02 | Confirmation lacks cancellation option | F24 | Unverified |
| C03 | Reversed ranges appear accepted | F10 | Assumption-dependent |
| C04 | Specific numeric temperatures have no range validation | F22 | Assumption-dependent |
| C05 | Python time parser may accept non-padded time components | F20 | Assumption-dependent |
| C06 | No-argument CLI prints help; internal defaults exist but application of defaults is not externally demonstrated | F02 | Needs clarification |
| C07 | No scheduling mechanism is visible in the supplied script | F25 | Coverage blocked / design gap |

The professor's Pytest examples also use an inconsistent method name, assume returned strings rather than printed output, and omit a required argument. These are test-design pitfalls, not automatically product defects.

## 8. Execution history

| Run | Application version | Date/time | Change | Collected | Passed | Failed | Skipped | Errors | Reports |
|---|---|---|---|---|---|---|---|---|---|
| 000 | v0.0.0 | Pending | Original baseline | Pending | Pending | Pending | Pending | Pending | Pending |

Track xfail/xpass separately if used. Do not use expected-failure markers to hide confirmed baseline defects.

## 9. Confirmed defect log

No confirmed defects have been recorded yet.

For each defect record: ID, requirement, failing test IDs, reproduction command, expected result, actual result, severity, first observed run, root cause, exact fix, application revision, verification run and status.

## 10. Presentation evidence and completion criteria

Preserve the original source revision, test inventory, baseline and subsequent reports, defect log, code diffs, final results, and coverage limitations. The presentation will explain equivalence classes, boundary tests, automation, baseline versus final pass/fail counts, individual defect fixes, and regression prevention.

Phase 1 is complete when all agreed executable functional tests pass, confirmed defects are verified, no new regressions remain, and any blocked or ambiguous requirements are explicitly documented. Phase 2 will address non-functional requirements using ProcessBuilder/JUnit. Phase 3 will consolidate the evidence into the presentation.

## 11. Course references

- Lab/Project Testing in SDLC - The task description
- Lab/Project Testing in SDLC - Python script
- Lab/Project Testing in SDLC - establishing regression framework
- Lab/Project Testing in SDLC - an example of the Pytest
- Lab/Project Testing in SDLC - Manual Test Case Example

The test IDs, local version labels, folder layout, report naming, and one-defect-per-revision workflow are project conventions, not instructor-mandated formats.


## Regression Execution Record: Run 000

### Baseline Information

- Application version: v0.0.0
- Test suite version: v1.0
- Execution number: 000
- Execution date: December 8, 2026
- Execution type: Initial baseline
- Operating system: macOS (Darwin)
- Python version: 3.12.0
- Pytest version: 9.2.0
- Application modifications: None
- Testing scope: Functional requirements

### Execution Results

| Metric | Result |
|---|---:|
| Planned test scenarios | 29 |
| Collected test cases | 43 |
| Executed test cases | 41 |
| Passed | 34 |
| Failed | 7 |
| Skipped | 2 |
| Warnings | 1 |
| Execution duration | 1.23 seconds |
| Executed test pass rate | 82.93% |
| Overall test pass percentage | 79.07% |

### Results by User Story

| User Story | Total | Passed | Failed | Skipped |
|---|---:|---:|---:|---:|
| US1: Temperature Range | 17 | 15 | 1 | 1 |
| US2: Specific Temperature | 22 | 15 | 6 | 1 |
| US3: Reset Functionality | 4 | 4 | 0 | 0 |
| Total | 43 | 34 | 7 | 2 |

### Defect Register

| Defect ID | Test ID | Description | Classification | Status |
|---|---|---|---|---|
| BUG-001 | F16 | Incomplete missing start-time error message | Requirement violation | Open |
| BUG-002 | F10 | Reversed temperature range accepted | Assumption-based | Open |
| BUG-003 | F20 | Incorrectly formatted start and end times accepted | Assumption-based | Open |
| BUG-004 | F22 | Specific temperatures outside proposed limits accepted | Assumption-based | Open |
| BUG-005 | F24 | Missing cancellation option in confirmation message | Requirement violation | Open |

Seven failed test cases were grouped into five distinct defect candidates based on their underlying causes.

### Blocked Test Scenarios

- F02: Default CLI behavior without arguments is not observably specified.
- F25: No scheduling or clock interface is available to verify temperature maintenance over time.

### Execution Warning

One Pytest deprecation warning was generated by the AnyIO plugin. This warning is unrelated to the MyThermo application and is excluded from the application defect register.

### Evidence Files

- reports/run_000_baseline.txt
- reports/run_000_baseline.xml

### Baseline Conclusion

The original application successfully passed 34 of 41 executed functional test cases. Seven test cases failed, identifying five distinct defect candidates. Two additional test cases remain blocked.

All reset functionality tests passed. Specific-temperature functionality contained the highest number of failures.

The original application and baseline execution results will be preserved. Subsequent application versions will address one defect at a time, followed by execution of the complete regression suite.

### Next Action

Correct BUG-001 and execute Run 001 against application version v0.0.1.

## Regression Execution Record: Run 001

### Execution Information

- Application version: v0.0.1
- Test suite version: v1.0
- Execution number: 001
- Execution date: December 8, 2026
- Execution type: Defect correction and regression testing
- Defect addressed: BUG-001
- Associated test case: F16
- Test suite modifications: None

### Defect Correction

**Defect:** Incomplete missing start-time error message.

**Root cause:** The command-line validation logic rejected commands without a start time but did not provide the complete error message specified in the manual test case.

**Original implementation:**

`parser.error("tstart is required when setting a specific temperature")`

**Corrected implementation:**

`parser.error("Start time is required for setting a specific temperature. Please supply the value in the format HH:MM and run again.")`

### Execution Results

| Metric | Run 000 | Run 001 |
|---|---:|---:|
| Total test cases | 43 | 43 |
| Passed | 34 | 35 |
| Failed | 7 | 6 |
| Skipped | 2 | 2 |
| Warnings | 1 | 1 |
| Execution duration | 1.23s | 1.23s |
| Executed test pass rate | 82.93% | 85.37% |

### Verification

- F16 changed from FAILED to PASSED.
- All 34 previously passing test cases remained successful.
- No new regressions were detected.
- The remaining six failed test cases are unchanged.
- The two blocked test scenarios remain skipped.
- BUG-001 status: CLOSED.

### Evidence Files

- reports/run_001_bug001.txt
- reports/run_001_bug001.xml

### Conclusion

The first defect correction successfully resolved the missing start-time error message without introducing any new detected regressions. The functional regression pass rate increased from 82.93% to 85.37%.

### Next Action

Correct BUG-002, which allows reversed temperature ranges, and execute Run 002 against application version v0.0.2.

## Regression Execution Record: Run 002

### Execution Information

- Application version: v0.0.2
- Test suite version: v1.0
- Execution number: 002
- Execution date: December 8, 2026
- Execution type: Defect correction and regression testing
- Defect addressed: BUG-002
- Associated test case: F10
- Test suite modifications: None

### Defect Correction

**Defect:** Reversed temperature ranges accepted by the application.

**Root cause:** The application validated the minimum and maximum temperatures individually but did not verify their relative ordering.

**Correction:** Added a validation condition that rejects a temperature range when the minimum temperature is greater than the maximum temperature.

**Added implementation:**

```python
if rmin > rmax:
    parser.error(
        "Invalid range: minimum temperature cannot "
        "be greater than maximum temperature."
    )
```

**Design assumption:** The minimum temperature must be less than or equal to the maximum temperature. Equal endpoints remain valid. This ordering rule is a documented interpretation of the functional requirements.

### Execution Results

| Metric | Run 000 | Run 001 | Run 002 |
|---|---:|---:|---:|
| Total test cases | 43 | 43 | 43 |
| Passed | 34 | 35 | 36 |
| Failed | 7 | 6 | 5 |
| Skipped | 2 | 2 | 2 |
| Warnings | 1 | 1 | 1 |
| Execution duration | 1.23s | 1.23s | 1.26s |
| Executed test pass rate | 82.93% | 85.37% | 87.80% |

### Verification

- F10 changed from FAILED to PASSED.
- F16 remained successful following the previous correction.
- All 35 previously passing tests remained successful.
- Valid temperature ranges and boundary values continued to pass.
- Equal minimum and maximum temperatures remained accepted.
- No new regressions were detected.
- BUG-002 status: CLOSED.

### Evidence Files

- reports/run_002_bug002.txt
- reports/run_002_bug002.xml

### Conclusion

The second defect correction successfully prevented reversed temperature ranges without introducing new detected regressions. The executed test pass rate increased to 87.80%, compared with the original baseline of 82.93%.

Two of the five identified defect candidates have now been resolved.

### Next Action

Correct BUG-003 by enforcing strict HH:MM time formatting for both start and end times, followed by Run 003 against application version v0.0.3.

## Regression Execution Record: Run 003

### Execution Information

- Application version: v0.0.3
- Test suite version: v1.0
- Execution number: 003
- Execution date: December 8, 2026
- Execution type: Defect correction and regression testing
- Defect addressed: BUG-003
- Associated test case: F20 (two parameterized cases)
- Test suite modifications: None

### Defect Correction

**Defect:** Incorrectly formatted start and end times were accepted by the application.

**Root cause:** Python's datetime.strptime() function accepts certain time strings without leading zeros, even when the specified format is HH:MM.

**Correction:** Imported Python's built-in regular expression module and added strict format validation before converting the input into datetime objects.

**Added implementation:**

```python
if not re.fullmatch(r"[0-9]{2}:[0-9]{2}", args.tstart):
    raise ValueError("Invalid start time format")

if args.tend is not None:
    if not re.fullmatch(r"[0-9]{2}:[0-9]{2}", args.tend):
        raise ValueError("Invalid end time format")
```

The existing datetime validation was retained to ensure that hours and minutes represent valid times.

**Design assumption:** The HH:MM requirement is interpreted as requiring exactly two digits for both hours and minutes.

### Execution Results

| Metric | Run 000 | Run 001 | Run 002 | Run 003 |
|---|---:|---:|---:|---:|
| Total test cases | 43 | 43 | 43 | 43 |
| Passed | 34 | 35 | 36 | 38 |
| Failed | 7 | 6 | 5 | 3 |
| Skipped | 2 | 2 | 2 | 2 |
| Warnings | 1 | 1 | 1 | 1 |
| Execution duration | 1.23s | 1.23s | 1.26s | 1.24s |
| Executed test pass rate | 82.93% | 85.37% | 87.80% | 92.68% |

### Verification

- Both F20 parameterized test cases changed from FAILED to PASSED.
- All 36 previously passing tests remained successful.
- Valid time boundaries continued to pass.
- Invalid hour and minute values continued to be rejected.
- Optional end-time functionality remained successful.
- Previous corrections BUG-001 and BUG-002 remained verified.
- No new regressions were detected.
- BUG-003 status: CLOSED.

### Evidence Files

- reports/run_003_bug003.txt
- reports/run_003_bug003.xml

### Conclusion

The third defect correction successfully enforced strict HH:MM time formatting for both start and end times. Two previously failing test cases were resolved without introducing any new detected regressions.

The executed test pass rate increased to 92.68%, representing an improvement of 9.76 percentage points over the original baseline.

Three of the five original defect candidates have now been resolved.

### Next Action

Correct BUG-004 by introducing numeric range validation for specific temperature settings, followed by Run 004 against application version v0.0.4.s

## Regression Execution Record: Run 004

### Execution Information

- Application version: v0.0.4
- Test suite version: v1.0
- Execution number: 004
- Execution date: December 8, 2026
- Execution type: Defect correction and regression testing
- Defect addressed: BUG-004
- Associated test case: F22 (two parameterized cases)
- Test suite modifications: None

### Defect Correction

**Defect:** Specific temperatures outside the proposed valid temperature limits were accepted.

**Root cause:** The command-line application validated numeric temperature limits for range settings but did not perform equivalent validation for specific temperature settings.

**Correction:** Added numeric range validation before processing and applying specific temperature settings.

**Added implementation:**

```python
if not 62 <= args.tmpr <= 78:
    parser.error("Temperature must be between 62 and 78.")
```

**Design assumption:** The temperature limits of 62 through 78 degrees established for range settings are also applied to specific temperature settings.

**Implementation limitation:** Validation is performed at the command-line level. Direct calls to the set_temperature() method do not independently enforce these limits.

### Execution Results

| Metric | Run 000 | Run 001 | Run 002 | Run 003 | Run 004 |
|---|---:|---:|---:|---:|---:|
| Total test cases | 43 | 43 | 43 | 43 | 43 |
| Passed | 34 | 35 | 36 | 38 | 40 |
| Failed | 7 | 6 | 5 | 3 | 1 |
| Skipped | 2 | 2 | 2 | 2 | 2 |
| Warnings | 1 | 1 | 1 | 1 | 1 |
| Execution duration | 1.23s | 1.23s | 1.26s | 1.24s | 1.21s |
| Executed test pass rate | 82.93% | 85.37% | 87.80% | 92.68% | 97.56% |

### Verification

- F22 with temperature 61 changed from FAILED to PASSED.
- F22 with temperature 79 changed from FAILED to PASSED.
- Valid boundary temperatures of 62 and 78 continued to pass.
- All 38 previously passing tests remained successful.
- Previous corrections BUG-001, BUG-002 and BUG-003 remained verified.
- No new regressions were detected.
- BUG-004 status: CLOSED.

### Evidence Files

- reports/run_004_bug004.txt
- reports/run_004_bug004.xml

### Conclusion

The fourth defect correction successfully prevented specific temperature settings outside the adopted valid temperature limits. Two previously failing test cases were resolved without introducing any new detected regressions.

The executed test pass rate increased to 97.56%, representing an improvement of 14.63 percentage points over the original baseline.

Four of the five original defect candidates have now been resolved. One failing test case and two blocked test scenarios remain.

### Next Action

Correct BUG-005 by including cancellation guidance in the specific-temperature confirmation message, followed by Run 005 against application version v0.0.5.

## Regression Execution Record: Run 005

### Execution Information

- Application version: v0.0.5
- Test suite version: v1.0
- Execution number: 005
- Execution date: December 8, 2026
- Execution type: Defect correction and regression testing
- Defect addressed: BUG-005
- Associated test case: F24
- Test suite modifications: None

### Defect Correction

**Defect:** The specific-temperature confirmation message did not include a cancellation option.

**Root cause:** The set_temperature() method displayed the selected temperature and time period but omitted instructions for cancelling the setting.

**Correction:** Added cancellation guidance referencing the existing reset command.

**Added implementation:**

```python
print("To cancel this setting, use the --reset command.")
```

**Design decision:** The existing reset command is used as the proposed cancellation mechanism rather than introducing a separate command.

**Implementation limitation:** F24 verifies the presence of cancellation guidance. Cancellation across separate CLI executions has not yet been verified because the application does not persist thermostat settings between processes.

### Execution Results

| Metric | Run 000 | Run 001 | Run 002 | Run 003 | Run 004 | Run 005 |
|---|---:|---:|---:|---:|---:|---:|
| Total test cases | 43 | 43 | 43 | 43 | 43 | 43 |
| Passed | 34 | 35 | 36 | 38 | 40 | 41 |
| Failed | 7 | 6 | 5 | 3 | 1 | 0 |
| Skipped | 2 | 2 | 2 | 2 | 2 | 2 |
| Warnings | 1 | 1 | 1 | 1 | 1 | 1 |
| Execution duration | 1.23s | 1.23s | 1.26s | 1.24s | 1.21s | 1.28s |
| Executed test pass rate | 82.93% | 85.37% | 87.80% | 92.68% | 97.56% | 100% |

### Verification

- F24 changed from FAILED to PASSED.
- All 40 previously passing test cases remained successful.
- All seven original test failures have been resolved.
- All five original defect candidates have been addressed against the original test suite.
- No new regressions were detected.
- BUG-005 confirmation-message correction: CLOSED.
- Two functional test scenarios remain blocked.

### Evidence Files

- reports/run_005_bug005.txt
- reports/run_005_bug005.xml

### Original Regression Cycle Summary

The original functional regression test suite was executed six times against six successive application versions. Five targeted defect corrections resolved seven initially failing test cases.

The executed test pass rate improved from 82.93% to 100%, an increase of 17.07 percentage points.

A total of 246 test case executions were completed across the six runs, excluding skipped tests. No previously passing test became unsuccessful during the defect correction cycle.

### Remaining Coverage Limitations

- F02: Default CLI behavior without arguments.
- F25: Actual scheduled temperature behavior.
- Cancellation across separate CLI executions remains unverified.
- One unrelated AnyIO dependency deprecation warning remains.

### Conclusion

The original defect correction cycle has been successfully completed with zero failing tests. However, complete functional verification cannot yet be claimed because two planned scenarios remain unverified.

The original test suite and execution history will be preserved before extending the regression framework.

### Next Action

Introduce test suite version v1.1 and address previously blocked functional scenarios, beginning with F02.

## Regression Execution Record: Run 006 Retry 01

### Execution Information

- Application version: v0.0.5
- Test suite version: v1.1
- Execution number: 006 Retry 01
- Execution date: December 8, 2026
- Execution type: Functional test coverage expansion
- Target test case: F02
- Application modifications: None

### Test Framework Correction

Removed the remaining skip instruction associated with F02, allowing the test to execute normally.

The test verifies that running MyThermo without command-line arguments produces a confirmation of the default temperature range of 69–73 degrees.

### Execution Results

| Metric | Run 005 | Run 006 | Run 006 Retry 01 |
|---|---:|---:|---:|
| Total test cases | 43 | 43 | 43 |
| Executed tests | 41 | 41 | 42 |
| Passed | 41 | 41 | 41 |
| Failed | 0 | 0 | 1 |
| Skipped | 2 | 2 | 1 |
| Warnings | 1 | 1 | 1 |
| Execution duration | 1.28s | 1.25s | 1.25s |
| Executed test pass rate | 100% | 100% | 97.62% |

### Newly Identified Behavior Gap

- Defect ID: BUG-006
- Associated test: F02
- Associated requirement: US1-AC2
- Description: No-argument execution displays the help menu instead of confirming the default temperature range.
- Expected behavior: Confirm the default range of 69–73 degrees.
- Actual behavior: Display command-line help.
- Root cause: The final else branch in main() calls parser.print_help().
- Classification: Functional behavior gap under the adopted design assumption.
- Status: OPEN.

### Verification

- F02 was successfully activated.
- F02 changed from SKIPPED to FAILED.
- All 41 previously passing tests remained successful.
- F25 remains skipped.
- No new application regressions were detected.
- The application remains unchanged at version v0.0.5.

### Evidence Files

The latest execution log identifies reports/run_006_f02_baseline.xml

## Regression Execution Record: Run 007

### Execution Information

- Application version: v0.0.6
- Test suite version: v1.1
- Execution number: 007
- Execution date: December 8, 2026
- Execution type: Defect correction and regression testing
- Defect addressed: BUG-006
- Associated test case: F02
- Test suite modifications: None

### Defect Correction

**Defect:** Executing the application without arguments displayed help instead of confirming the default temperature range.

**Root cause:** The final else branch of main() called parser.print_help() rather than applying the default temperature range.

**Correction:** Replaced the final else branch with logic that applies the default range when no arguments are provided.

**Corrected implementation:**

```python
else:
    if args.tstart is None and args.tend is None:
        thermo.set_range(69, 73)
    else:
        parser.error(
            "A specific temperature (-tmpr) is required "
            "when providing start or end times."
        )
```

**Design decision:** No-argument execution applies and confirms the default temperature range. Explicit help commands remain available.

**Additional implementation change:** Added defensive validation for time arguments supplied without a specific temperature. This additional behavior has not yet been independently verified.

### Execution Results

| Metric | Run 006 Retry 01 | Run 007 |
|---|---:|---:|
| Total test cases | 43 | 43 |
| Executed tests | 42 | 42 |
| Passed | 41 | 42 |
| Failed | 1 | 0 |
| Skipped | 1 | 1 |
| Warnings | 1 | 1 |
| Execution duration | 1.25s | 1.18s |
| Executed test pass rate | 97.62% | 100% |
| Overall test pass percentage | 95.35% | 97.67% |

### Verification

- F02 changed from FAILED to PASSED.
- All 41 previously passing tests remained successful.
- All five original defect corrections remained verified.
- No new regressions were detected.
- BUG-006 status: CLOSED.
- F25 remains blocked.

### Evidence Files

- reports/run_007_bug006.txt
- reports/run_007_bug006.xml

### Conclusion

The sixth defect correction successfully made the default temperature range observable through the command-line interface. All 42 executable functional test cases now pass.

One remaining functional scenario, F25, requires a testable scheduling mechanism.

### Next Action

Introduce test suite version v1.2 and activate F25 to verify simulated scheduled temperature behavior.

## Regression Execution Record: Run 008

### Execution Information

- Application version: v0.0.6
- Test suite version: v1.2
- Execution number: 008
- Execution date: December 8, 2026
- Execution type: Functional test coverage expansion
- Target test scenario: F25
- Application modifications: None

### Test Suite Expansion

The previously skipped F25 scenario was replaced with 21 executable scheduling test cases.

The new tests use a proposed get_active_setting() method to evaluate thermostat behavior at simulated times.

| Test Group | Cases |
|---|---:|
| Standard scheduled operation | 6 |
| Optional end time | 3 |
| Overnight scheduling | 6 |
| Equal start and end times | 3 |
| Default temperature setting | 1 |
| Custom temperature range | 1 |
| Schedule cancellation through reset | 1 |
| Total | 21 |

The total regression suite increased from 43 to 63 collected test cases. All previously skipped scenarios are now executable.

### Execution Results

| Metric | Run 007 | Run 008 |
|---|---:|---:|
| Total test cases | 43 | 63 |
| Executed tests | 42 | 63 |
| Passed | 42 | 42 |
| Failed | 0 | 21 |
| Skipped | 1 | 0 |
| Warnings | 1 | 1 |
| Execution duration | 1.18s | 1.34s |
| Executed test pass rate | 100% | 66.67% |

### Newly Identified Defect

- Defect ID: BUG-007
- Associated test scenario: F25
- Associated requirement: US2-AC2
- Description: Missing scheduled temperature evaluation capability.
- Expected behavior: Determine the active thermostat setting based on a supplied simulated time.
- Actual behavior: All scheduling evaluation tests fail with AttributeError because get_active_setting() is not implemented.
- Root cause: The application stores scheduling information without evaluating the active temperature setting.
- Classification: Missing functional capability.
- Proposed severity: High.
- Status: OPEN.

All 21 failures are associated with the same missing capability and are recorded under one defect ID.

### Adopted Scheduling Design

- Scheduled periods are evaluated as daily time-of-day intervals.
- The start boundary is inclusive.
- The end boundary is exclusive.
- The default range is used outside the scheduled period.
- A schedule without an end time remains active from its start time until midnight and repeats daily.
- Overnight schedules are supported.
- Equal start and end times represent an empty scheduled interval.
- Reset cancels the schedule and restores default settings.
- The active setting is represented by a tuple identifying either range mode or specific-temperature mode.

These rules are documented design assumptions where the original requirements do not specify exact behavior.

### Verification

- All 42 previously passing tests remained successful.
- All 21 newly introduced scheduling tests failed as expected.
- No tests remain skipped.
- No new regressions were detected in previously verified functionality.
- The application remains unchanged at version v0.0.6.

### Evidence Files

- reports/run_008_f25_baseline.txt
- reports/run_008_f25_baseline.xml

### Conclusion

The expanded regression suite successfully exposed the absence of a scheduled temperature evaluation mechanism.

The reduction in the overall pass rate reflects increased test coverage rather than a regression in previously verified functionality.

This execution establishes a test-driven development baseline for implementing the missing scheduling capability.

### Next Action

Implement get_active_setting() in the MyThermo class and execute Run 009 against application version v0.0.7.

### Scope Limitation

The proposed scheduling tests verify simulated temperature selection within a thermostat object. They do not establish continuous physical temperature control or persistence of settings across separate CLI executions.

## Regression Execution Record: Run 009

### Execution Information

- Application version: v0.0.7
- Test suite version: v1.2
- Execution number: 009
- Execution date: December 8, 2026
- Execution type: Defect correction and functional regression verification
- Defect addressed: BUG-007
- Associated test scenario: F25
- Test suite modifications: None

### Defect Correction

**Defect:** Missing scheduled temperature evaluation capability.

**Root cause:** The application stored specific temperatures and scheduling information but did not provide a mechanism to determine the active temperature setting at a given time.

**Correction:** Implemented the get_active_setting() method inside the MyThermo class.

**Added implementation:**

```python
def get_active_setting(self, current_time):
    if self.tmpr is None or self.tstart is None:
        return ("range", self.rmin, self.rmax)

    now = current_time.time()
    start = self.tstart.time()

    if self.tend is None:
        active = now >= start
    else:
        end = self.tend.time()

        if start == end:
            active = False
        elif start < end:
            active = start <= now < end
        else:
            active = now >= start or now < end

    if active:
        return ("specific", self.tmpr)

    return ("range", 69, 73)
```

### Execution Results

| Metric | Run 008 | Run 009 |
|---|---:|---:|
| Total test cases | 63 | 63 |
| Executed tests | 63 | 63 |
| Passed | 42 | 63 |
| Failed | 21 | 0 |
| Skipped | 0 | 0 |
| Warnings | 1 | 1 |
| Execution duration | 1.34s | 1.22s |
| Executed test pass rate | 66.67% | 100% |

### Scheduling Verification

| Test Group | Passed | Failed |
|---|---:|---:|
| Standard scheduled operation | 6 | 0 |
| Optional end time | 3 | 0 |
| Overnight scheduling | 6 | 0 |
| Equal start and end times | 3 | 0 |
| Default temperature setting | 1 | 0 |
| Custom temperature range | 1 | 0 |
| Schedule cancellation through reset | 1 | 0 |
| Total | 21 | 0 |

### Regression Verification

- All 21 newly introduced scheduling tests changed from FAILED to PASSED.
- All 42 previously passing tests remained successful.
- All seven recorded defect corrections have been verified against their associated tests.
- No new regressions were detected.
- No test scenarios remain skipped.
- BUG-007 status: CLOSED for simulated schedule evaluation.

### Evidence Files

- reports/run_009_bug007.txt
- reports/run_009_bug007.xml

### Functional Regression Milestone

Run 009 represents the first execution in which every collected functional regression test passed without failures or skipped tests.

The regression framework successfully demonstrated defect identification, targeted defect correction, regression verification, equivalence partitioning, boundary value analysis, parameterized testing and test-driven development.

### Remaining Limitations

- Scheduling is evaluated through a simulated clock within a Python object.
- Continuous thermostat operation is not verified.
- Settings are not persisted across separate command-line executions.
- Cancellation through reset is verified within the same thermostat object, but cross-process cancellation is not verified.
- Switching directly from a scheduled temperature to a custom range has not been independently verified.
- Certain validation and scheduling rules are based on documented design assumptions.
- One unrelated AnyIO dependency deprecation warning remains.

### Conclusion

The expanded functional regression suite achieved a 100% pass rate across all 63 collected test cases.

All recorded defects and behavior gaps have been addressed within the defined test scope. The application is ready for the next testing phase, subject to the documented limitations.

### Next Action

Archive application version v0.0.7 and test suite version v1.2. Preserve all regression evidence and prepare the non-functional testing framework using Java ProcessBuilder and JUnit.

