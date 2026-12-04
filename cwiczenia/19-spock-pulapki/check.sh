#!/usr/bin/env bash
# Check for exercise 19-spock-pulapki (the description is printed below)
# Run: ./cwiczenia/19-spock-pulapki/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 19-spock-pulapki: Pułapki Spocka"
run_tests "$CW_DIR"
min_tests 6 "(testów nie usuwamy)"
main_unchanged "$CW_DIR" 858403fc90d8629f
mutants "$CW_DIR" 6
summary
