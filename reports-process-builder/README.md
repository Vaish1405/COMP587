# Saved test evidence

- `run-001/java-tests.txt`: first Java run, 26 passed and one runner-cleanup failure.
- `run-001/python-regression.txt` and `.xml`: separate check of the original Python suite, 63 passed.
- `run-002/java-tests.txt`: final Java run, 27 passed.
- `run-002/junit/`: final JUnit XML, including per-test command output.

These are saved milestone reports. New local runs write to `tests-process-builder/target/surefire-reports` and do not overwrite these folders.

See [results and interpretation](../documentation-process-builder/RESULTS.md).
