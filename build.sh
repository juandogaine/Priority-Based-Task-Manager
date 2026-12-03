#!/usr/bin/env bash
# Usage: ./build.sh [build|run|demo|console|console-demo|test|clean]
#   run / demo                 -> desktop GUI (Swing)
#   console / console-demo     -> console menu
set -euo pipefail
cd "$(dirname "$0")"

build() {
    rm -rf out
    javac -encoding UTF-8 -Xlint:all,-serial -d out $(find src -name "*.java")
}

case "${1:-run}" in
    build)        build ;;
    run)          build && java -cp out taskmanager.Main ;;
    demo)         build && java -cp out taskmanager.Main --demo ;;
    console)      build && java -cp out taskmanager.Main --console ;;
    console-demo) build && java -cp out taskmanager.Main --console --demo ;;
    test)
        build
        rm -rf out-test
        javac -encoding UTF-8 -cp out -d out-test $(find test -name "*.java")
        java -cp out:out-test taskmanager.TestRunner
        ;;
    clean) rm -rf out out-test ;;
    *) echo "Usage: $0 [build|run|demo|console|console-demo|test|clean]"; exit 1 ;;
esac
