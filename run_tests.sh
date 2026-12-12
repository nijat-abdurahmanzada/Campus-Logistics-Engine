
#!/usr/bin/env bash

# Builds the project and runs every test class using Java 21.
# Usage: ./run_tests.sh
# Exit code is 0 only if the build succeeds and every test passes.

cd "$(dirname "$0")" || exit 1

echo "Checking Java 21..."

# Use JAVA_HOME if available, otherwise use Java from PATH.
if [[ -n "${JAVA_HOME:-}" ]]; then
    JAVA="$JAVA_HOME/bin/java"
    JAVAC="$JAVA_HOME/bin/javac"
else
    JAVA="$(command -v java 2>/dev/null)"
    JAVAC="$(command -v javac 2>/dev/null)"
fi

if [[ -z "$JAVA" || ! -x "$JAVA" ]]; then
    echo "ERROR: Java runtime not found."
    exit 1
fi

if [[ -z "$JAVAC" || ! -x "$JAVAC" ]]; then
    echo "ERROR: Java compiler not found."
    exit 1
fi

JAVA_VERSION=$("$JAVA" -version 2>&1 | head -n 1)
JAVAC_VERSION=$("$JAVAC" -version 2>&1)

echo "Using:"
echo "$JAVA_VERSION"
echo "$JAVAC_VERSION"

# Verify that both Java tools use version 21.
JAVA_MAJOR=$("$JAVA" -version 2>&1 | head -n 1 | sed -E 's/.*version "([0-9]+).*/\1/')
JAVAC_MAJOR=$("$JAVAC" -version 2>&1 | awk '{print $2}' | cut -d. -f1)

if [[ "$JAVA_MAJOR" != "21" || "$JAVAC_MAJOR" != "21" ]]; then
    echo "ERROR: Both java and javac must be version 21."
    exit 1
fi

echo
echo "Building..."

rm -rf out
mkdir -p out

"$JAVAC" -d out \
    Main.java \
    cli/*.java \
    dispatcher/*.java \
    graph/*.java \
    models/*.java \
    structures/*.java \
    utils/*.java \
    tests/*.java

if [[ $? -ne 0 ]]; then
    echo "Compilation failed."
    exit 1
fi

TOTAL=0
FAILED=0
FAILED_NAMES=()

run_test() {
    local test="$1"

    echo
    echo "##### $test #####"

    ((TOTAL++))

    "$JAVA" -cp out "tests.$test"

    if [[ $? -ne 0 ]]; then
        ((FAILED++))
        FAILED_NAMES+=("$test")
        echo ">>> $test FAILED"
    fi
}

for test in \
    PackageBSTTest \
    VehicleListTest \
    RoutineQueueTest \
    EmergencyHeapTest \
    MinPriorityQueueTest \
    DijkstraTest \
    RequestTest \
    DispatcherTest \
    IntegrationTest \
    RoadClosureTest \
    ServiceWindowTest
do
    run_test "$test"
done

echo
echo "===== ALL TESTS ====="
echo "Test classes run:    $TOTAL"
echo "Test classes failed: $FAILED"

if [[ "$FAILED" -eq 0 ]]; then
    echo "ALL TESTS PASSED"
    exit 0
fi

echo "FAILED: ${FAILED_NAMES[*]}"
exit 1
