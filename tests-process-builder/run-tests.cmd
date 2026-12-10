@echo off
cd /d "%~dp0"
javac -cp "lib/*" MyThermoCLITest.java
if errorlevel 1 exit /b 1
java -cp ".;lib/*" org.junit.runner.JUnitCore MyThermoCLITest
