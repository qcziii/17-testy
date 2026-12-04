#!/usr/bin/env bash
# Check for exercise 21-testcontainers-od-zera (the description is printed below)
# Run: ./cwiczenia/21-testcontainers-od-zera/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 21-testcontainers-od-zera: Testcontainers od zera: magazyn na PostgreSQL"
require_docker
run_tests "$CW_DIR"
min_tests 6
require_test "$CW_DIR" 'PostgreSQLContainer' "Testy używają prawdziwego PostgreSQL z Testcontainers (PostgreSQLContainer)"
require_test "$CW_DIR" '@ServiceConnection|@DynamicPropertySource' "Aplikacja łączy się z bazą z kontenera (@ServiceConnection albo @DynamicPropertySource)"
main_unchanged "$CW_DIR" f55bea570a56a0e4
mutants "$CW_DIR" 6
summary
