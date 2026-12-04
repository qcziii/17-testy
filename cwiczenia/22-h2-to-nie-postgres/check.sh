#!/usr/bin/env bash
# Check for exercise 22-h2-to-nie-postgres (the description is printed below)
# Run: ./cwiczenia/22-h2-to-nie-postgres/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 22-h2-to-nie-postgres: H2 to nie PostgreSQL: przenieś testy na Testcontainers"
require_docker
run_tests "$CW_DIR"
min_tests 3
require_test "$CW_DIR" 'PostgreSQLContainer' "Testy działają na prawdziwym PostgreSQL (PostgreSQLContainer)"
forbid_test "$CW_DIR" 'jdbc:h2' "Testy nie łączą się już z H2"
if grep -q '<artifactId>h2</artifactId>' "$CW_DIR/pom.xml"; then bad "pom.xml nadal zawiera zależność H2: usuń ją"; else ok "pom.xml bez H2"; fi
main_unchanged "$CW_DIR" a62de0ee46e21e00
mutants "$CW_DIR" 3
summary
