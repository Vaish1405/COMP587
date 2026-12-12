"""Run one child command and emit its resource usage as one machine-readable line."""
import json
import os
import resource
import subprocess
import sys


def main():
    before = resource.getrusage(resource.RUSAGE_CHILDREN)
    child = subprocess.run(sys.argv[1:], stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    after = resource.getrusage(resource.RUSAGE_CHILDREN)
    # ru_maxrss is bytes on macOS and KiB on Linux.  This helper has no earlier children.
    peak = after.ru_maxrss if sys.platform == "darwin" else after.ru_maxrss * 1024
    measurement = {
        "exitCode": child.returncode,
        "cpuSeconds": (after.ru_utime - before.ru_utime) + (after.ru_stime - before.ru_stime),
        "peakRssBytes": peak,
        "platform": sys.platform,
    }
    sys.stdout.buffer.write(child.stdout)
    print("RESOURCE_MEASUREMENT=" + json.dumps(measurement), file=sys.stderr)
    return child.returncode


if __name__ == "__main__":
    sys.exit(main())
