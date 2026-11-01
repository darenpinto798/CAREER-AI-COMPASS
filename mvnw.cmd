@REM Maven Wrapper Batch File for CareerCompass AI
@echo off
setlocal

set "MAVEN_CMD="
if exist "C:\Users\hp\apache-maven\bin\mvn.cmd" (
    set "MAVEN_CMD=C:\Users\hp\apache-maven\bin\mvn.cmd"
)
if not defined MAVEN_CMD (
    for %%i in (mvn.cmd) do if not "%%~$PATH:i"=="" set "MAVEN_CMD=%%~$PATH:i"
)
if not defined MAVEN_CMD (
    where mvn.cmd >nul 2>&1
    if not errorlevel 1 set "MAVEN_CMD=mvn.cmd"
)
if not defined MAVEN_CMD (
    set "MAVEN_CMD=mvn"
)

call "%MAVEN_CMD%" %*
