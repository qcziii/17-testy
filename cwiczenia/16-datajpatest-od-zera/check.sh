#!/usr/bin/env bash
# Check for exercise 16-datajpatest-od-zera (the description is printed below)
# Run: ./cwiczenia/16-datajpatest-od-zera/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 16-datajpatest-od-zera: @DataJpaTest od zera: zapytania repozytorium"
run_tests "$CW_DIR"
min_tests 6
require_test "$CW_DIR" '@DataJpaTest' "Test wycinka JPA (@DataJpaTest)"
main_unchanged "$CW_DIR" a1b7578d59f949e4
mutants "$CW_DIR" 6
summary
