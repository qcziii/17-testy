#!/usr/bin/env bash
# Check for exercise 20-spock-i-spring (the description is printed below)
# Run: ./cwiczenia/20-spock-i-spring/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 20-spock-i-spring: Spock i Spring: test kontrolera"
run_tests "$CW_DIR"
min_tests 6
require_test "$CW_DIR" 'extends Specification' "Specyfikacja Spocka"
require_test "$CW_DIR" '@WebMvcTest' "Test wycinka webowego (@WebMvcTest)"
require_test "$CW_DIR" '@SpringBean' "Serwis zastąpiony mockiem Spocka (@SpringBean)"
forbid_test "$CW_DIR" 'Mockito|org\.junit' "Bez Mockito i JUnit"
main_unchanged "$CW_DIR" 7114a588b74c0794
mutants "$CW_DIR" 6
summary
