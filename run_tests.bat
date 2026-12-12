@echo off
setlocal EnableExtensions
rem Builds the project and runs every test class.
rem Works on any Windows machine that has a JDK 21 or newer. No paths are hard-coded.
rem Usage: run_tests.bat
rem Exit code is 0 only if the build succeeds and every test class passes.
rem
rem How the JDK is found (first match wins; java and javac always come from the same JDK):
rem   1. the java and javac that are already on PATH, if both are version 21 or newer
rem   2. the JDK in JAVA_HOME
rem   3. JDKs in the usual install folders (Program Files\Java, Eclipse Adoptium, Microsoft, ...)

cd /d "%~dp0"

set "ORIG_PATH=%PATH%"

echo Looking for JDK 21 or newer...

call :checkjava
if not errorlevel 1 goto :found

if defined JAVA_HOME (
    call :trycandidate "%JAVA_HOME%"
    if not errorlevel 1 goto :found
)

for %%R in ("%ProgramFiles%\Java" "%ProgramFiles%\Eclipse Adoptium" "%ProgramFiles%\Microsoft" "%ProgramFiles%\Amazon Corretto" "%ProgramFiles%\Zulu" "%ProgramFiles%\BellSoft" "%LOCALAPPDATA%\Programs\Eclipse Adoptium") do (
    if exist "%%~R" (
        for /d %%D in ("%%~R\*") do (
            if exist "%%~D\bin\javac.exe" (
                call :trycandidate "%%~D"
                if not errorlevel 1 goto :found
            )
        )
    )
)

echo ERROR: No JDK 21 or newer was found.
echo Install JDK 21 (for example from https://adoptium.net) or set JAVA_HOME to it,
echo then run this script again.
exit /b 1

:found
echo Using:
java -version
javac -version
echo.

echo Building...
if exist out rmdir /s /q out
mkdir out
javac -d out Main.java cli\*.java dispatcher\*.java graph\*.java models\*.java structures\*.java utils\*.java tests\*.java
if errorlevel 1 (
    echo Compilation failed.
    exit /b 1
)

set TOTAL=0
set FAILED=0
set FAILED_NAMES=

for %%T in (PackageBSTTest VehicleListTest RoutineQueueTest EmergencyHeapTest MinPriorityQueueTest DijkstraTest RequestTest DispatcherTest IntegrationTest RoadClosureTest ServiceWindowTest) do call :runtest %%T

echo.
echo ===== ALL TESTS =====
echo Test classes run:    %TOTAL%
echo Test classes failed: %FAILED%

if "%FAILED%"=="0" (
    echo ALL TESTS PASSED
    exit /b 0
)

echo FAILED:%FAILED_NAMES%
exit /b 1

rem ---------------------------------------------------------------
rem :runtest <TestClassName>   runs one test class from the tests package
rem ---------------------------------------------------------------
:runtest
echo.
echo ##### %1 #####
set /a TOTAL+=1
java -cp out tests.%1
if errorlevel 1 (
    set /a FAILED+=1
    set "FAILED_NAMES=%FAILED_NAMES% %1"
    echo ^>^>^> %1 FAILED
)
exit /b 0

rem ---------------------------------------------------------------
rem :trycandidate <JDK folder>   puts that JDK's bin first on PATH and checks it
rem ---------------------------------------------------------------
:trycandidate
set "PATH=%~1\bin;%ORIG_PATH%"
call :checkjava
exit /b %errorlevel%

rem ---------------------------------------------------------------
rem :checkjava   exit code 0 if both java and javac on PATH are version 21 or newer
rem ---------------------------------------------------------------
:checkjava
set "JV="
set "RV="
set "JMAJOR=0"
set "RMAJOR=0"
for /f "tokens=2" %%V in ('javac -version 2^>^&1 ^| findstr /b /c:"javac "') do set "JV=%%V"
for /f "tokens=3" %%V in ('java -version 2^>^&1 ^| findstr /i /c:" version "') do set "RV=%%~V"
if defined JV for /f "tokens=1 delims=.-_+" %%M in ("%JV%") do set /a JMAJOR=%%M
if defined RV for /f "tokens=1 delims=.-_+" %%M in ("%RV%") do set /a RMAJOR=%%M
if %JMAJOR% GEQ 21 if %RMAJOR% GEQ 21 exit /b 0
exit /b 1
