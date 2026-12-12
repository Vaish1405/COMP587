#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
MODE="${1:-all}"
javac -cp 'lib/*' ApplicationRunner.java MyThermoCLITest.java MyThermoPerformanceTest.java MyThermoResourceTest.java MyThermoReliabilityTest.java
case "$MODE" in
 functional) CLASSES=MyThermoCLITest;; performance) CLASSES=MyThermoPerformanceTest;; resource) CLASSES=MyThermoResourceTest;; reliability) CLASSES=MyThermoReliabilityTest;; all) CLASSES='MyThermoCLITest MyThermoPerformanceTest MyThermoResourceTest MyThermoReliabilityTest';;
 *) echo "Usage: $0 [functional|performance|resource|reliability|all]"; exit 2;; esac
java -cp '.:lib/*' org.junit.runner.JUnitCore $CLASSES
