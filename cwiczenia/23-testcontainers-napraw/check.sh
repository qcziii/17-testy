#!/usr/bin/env bash
# Check for exercise 23-testcontainers-napraw (the description is printed below)
# Run: ./cwiczenia/23-testcontainers-napraw/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 23-testcontainers-napraw: Testcontainers do naprawy: kontenery, porty i wiszący JVM"
require_docker
run_tests "$CW_DIR"
min_tests 5
forbid_test "$CW_DIR" 'org\.testcontainers\.containers\.PostgreSQLContainer' "Nowa klasa z Testcontainers 2: org.testcontainers.postgresql.PostgreSQLContainer"
forbid_test "$CW_DIR" 'localhost:5432|:5432/' "Żadnych na sztywno wpisanych adresów bazy (localhost:5432)"
forbid_test "$CW_DIR" '@DirtiesContext' "Bez @DirtiesContext"
max_contexts "$CW_DIR" 1
main_unchanged "$CW_DIR" 0fd79e7372ed5799
mutants "$CW_DIR" 6
summary
