# MyThermo: ProcessBuilder lab

Java launches the Python thermostat and checks its command-line feedback. Testers can add cases in a text file without writing Python.

Start with [the setup and run guide](documentation-process-builder/README.md).

On Windows, open a terminal in `tests-process-builder` and run:

```powershell
.\run-tests.cmd
```

Java 17 or newer and Python 3 are required. The first run downloads Maven and JUnit, so it needs internet access. Maven does not need to be installed separately.

New work is kept in these folders:

| Folder | Contents |
|---|---|
| `application-process-builder` | Unchanged copy of the current Python application used by these tests |
| `archive-process-builder` | Preserved source snapshot and provenance |
| `documentation-process-builder` | Run guide, test plan, results, and limitations |
| `tests-process-builder` | Java/JUnit project, editable cases, settings, and Maven wrapper |
| `reports-process-builder` | Saved evidence from the verified run |

The existing application, tests, documentation, archive, reports, and root configuration files are unchanged.
