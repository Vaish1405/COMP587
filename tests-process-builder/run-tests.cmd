@echo off
setlocal
pushd "%~dp0"
set "MAVEN_USER_HOME=%CD%\.maven-cache"
call "%~dp0mvnw.cmd" "-Dmaven.repo.local=%CD%\.maven-cache\repository" test %*
set "test_result=%ERRORLEVEL%"
echo.
echo Test reports: %CD%\target\surefire-reports
popd
exit /b %test_result%
