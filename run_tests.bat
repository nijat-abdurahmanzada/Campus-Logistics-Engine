```bat
@echo off
rem Builds the project and runs every test class using Java 21.
rem Usage: run_tests.bat
rem Exit code is 0 only if the build succeeds and every test passes.

cd /d "%~dp0"

echo Checking Java 21...

set "JAVA_HOME=C:\Program Files\Java\jdk-21.0.10"
set "JAVA=%JAVA_HOME%\bin\java.exe"
set "JAVAC=%JAVA_HOME%\bin\javac.exe"

if not exist "%JAVA%" (
    echo ERROR: Java 21 runtime not found.
    echo Expected: %JAVA%
    exit /b 1
)

if not exist "%JAVAC%" (
    echo ERROR: Java 21 compiler not found.
    echo Expected: %JAVAC%
    exit /b 1
)

echo Using:
"%JAVA%" -version
"%JAVAC%" -version

echo.
echo Building...

if exist out rmdir /s /q out
mkdir out

"%JAVAC%" -d out Main.java cli\*.java dispatcher\*.java graph\*.java models\*.java structures\*.java utils\*.java tests\*.java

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

:runtest
echo.
echo ##### %1 #####
set /a TOTAL+=1

"%JAVA%" -cp out tests.%1

if errorlevel 1 (
    set /a FAILED+=1
    set "FAILED_NAMES=%FAILED_NAMES% %1"
    echo ^>^>^> %1 FAILED
)

exit /b 0
```