@echo off
cd /d "%~dp0"
javac -cp "lib/*" ApplicationRunner.java MyThermoCLITest.java MyThermoPerformanceTest.java MyThermoResourceTest.java MyThermoReliabilityTest.java
if errorlevel 1 exit /b 1
if "%MYTHERMO_PYTHON%"=="" set MYTHERMO_PYTHON=python
if "%1"=="performance" goto performance
if "%1"=="resource" goto resource
if "%1"=="reliability" goto reliability
java -cp ".;lib/*" org.junit.runner.JUnitCore MyThermoCLITest
if "%1"=="functional" exit /b %errorlevel%
java -cp ".;lib/*" org.junit.runner.JUnitCore MyThermoPerformanceTest MyThermoResourceTest MyThermoReliabilityTest
exit /b %errorlevel%
:performance
java -cp ".;lib/*" org.junit.runner.JUnitCore MyThermoPerformanceTest
exit /b %errorlevel%
:resource
java -cp ".;lib/*" org.junit.runner.JUnitCore MyThermoResourceTest
exit /b %errorlevel%
:reliability
java -cp ".;lib/*" org.junit.runner.JUnitCore MyThermoReliabilityTest
