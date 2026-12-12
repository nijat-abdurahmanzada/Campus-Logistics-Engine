#!/bin/sh
# Builds the project and runs every test class.
# Works on any Linux/macOS machine that has a JDK 21 or newer. No paths are hard-coded.
# Usage: sh run_tests.sh      (or ./run_tests.sh)
# Exit code is 0 only if the build succeeds and every test class passes.
#
# How the JDK is found (first match wins; java and javac always come from the same JDK):
#   1. the java and javac that are already on PATH, if both are version 21 or newer
#   2. the JDK in JAVA_HOME
#   3. JDKs in the usual install folders (/usr/lib/jvm, macOS JavaVirtualMachines, Homebrew, SDKMAN, ...)

cd "$(dirname "$0")" || exit 1

# Prints the major version of a version string such as 21.0.10, 22-ea or 1.8.0_431 (1.8 -> 1, i.e. too old).
major_of() {
    m=$(printf '%s' "$1" | sed -n 's/^\([0-9][0-9]*\).*/\1/p')
    echo "${m:-0}"
}

# check_jdk <bin directory>   (empty argument = use PATH)
# Returns 0 and sets JAVA_CMD / JAVAC_CMD if both tools exist and are version 21 or newer.
check_jdk() {
    if [ -n "$1" ]; then
        j="$1/java"
        c="$1/javac"
    else
        j=$(command -v java 2>/dev/null)
        c=$(command -v javac 2>/dev/null)
    fi

    [ -n "$j" ] && [ -x "$j" ] && [ -n "$c" ] && [ -x "$c" ] || return 1

    rv=$("$j" -version 2>&1 | sed -n 's/.* version "\([^"]*\)".*/\1/p' | head -n 1)
    cv=$("$c" -version 2>&1 | sed -n 's/^javac \([^ ]*\).*/\1/p' | head -n 1)

    [ "$(major_of "$rv")" -ge 21 ] && [ "$(major_of "$cv")" -ge 21 ] || return 1

    JAVA_CMD=$j
    JAVAC_CMD=$c
    return 0
}

echo "Looking for JDK 21 or newer..."

found=0

# 1. PATH
check_jdk "" && found=1

# 2. JAVA_HOME
if [ "$found" -eq 0 ] && [ -n "${JAVA_HOME:-}" ]; then
    check_jdk "$JAVA_HOME/bin" && found=1
fi

# 3. macOS helper, then the usual install folders
if [ "$found" -eq 0 ] && [ -x /usr/libexec/java_home ]; then
    home=$(/usr/libexec/java_home -v 21+ 2>/dev/null)
    [ -n "$home" ] && check_jdk "$home/bin" && found=1
fi

if [ "$found" -eq 0 ]; then
    for d in /usr/lib/jvm/* \
             /Library/Java/JavaVirtualMachines/*/Contents/Home \
             /opt/homebrew/opt/openjdk* /usr/local/opt/openjdk* \
             /opt/java/* /opt/jdk* \
             "$HOME"/.sdkman/candidates/java/* "$HOME"/.jdks/* ; do
        [ -d "$d/bin" ] || continue
        if check_jdk "$d/bin"; then
            found=1
            break
        fi
    done
fi

if [ "$found" -eq 0 ]; then
    echo "ERROR: No JDK 21 or newer was found."
    echo "Install JDK 21 (for example from https://adoptium.net) or set JAVA_HOME to it,"
    echo "then run this script again."
    exit 1
fi

echo "Using:"
"$JAVA_CMD" -version 2>&1 | head -n 1
"$JAVAC_CMD" -version 2>&1
echo

echo "Building..."
rm -rf out
mkdir out
"$JAVAC_CMD" -d out Main.java cli/*.java dispatcher/*.java graph/*.java models/*.java structures/*.java utils/*.java tests/*.java || {
    echo "Compilation failed."
    exit 1
}

TESTS="PackageBSTTest VehicleListTest RoutineQueueTest EmergencyHeapTest MinPriorityQueueTest DijkstraTest RequestTest DispatcherTest IntegrationTest RoadClosureTest ServiceWindowTest"

total=0
failed=0
failed_names=""

for t in $TESTS; do
    echo
    echo "##### $t #####"
    total=$((total + 1))
    if ! "$JAVA_CMD" -cp out "tests.$t"; then
        failed=$((failed + 1))
        failed_names="$failed_names $t"
        echo ">>> $t FAILED"
    fi
done

echo
echo "===== ALL TESTS ====="
echo "Test classes run:    $total"
echo "Test classes failed: $failed"

if [ "$failed" -eq 0 ]; then
    echo "ALL TESTS PASSED"
    exit 0
fi

echo "FAILED:$failed_names"
exit 1
