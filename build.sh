#!/usr/bin/env bash
# Kullanım: ./build.sh [build|run|demo|test|clean]
set -euo pipefail
cd "$(dirname "$0")"

build() {
    rm -rf out
    javac -encoding UTF-8 -d out $(find src -name "*.java")
}

case "${1:-run}" in
    build) build ;;
    run)   build && java -cp out taskmanager.Main ;;
    demo)  build && java -cp out taskmanager.Main --demo ;;
    test)
        build
        rm -rf out-test
        javac -encoding UTF-8 -cp out -d out-test $(find test -name "*.java")
        java -cp out:out-test taskmanager.TestRunner
        ;;
    clean) rm -rf out out-test ;;
    *) echo "Kullanım: $0 [build|run|demo|test|clean]"; exit 1 ;;
esac
