#!/usr/bin/env bash
# Check for exercise 01-pierwsze-testy (the description is printed below)
# Run: ./cwiczenia/01-pierwsze-testy/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 01-pierwsze-testy: Pierwsze testy: konto bankowe"
run_tests "$CW_DIR"
min_tests 8
require_test "$CW_DIR" 'assertThrows|assertThatThrownBy|assertThatExceptionOfType|assertThatIllegalArgumentException' "Testy sprawdzają wyjątki (assertThrows albo assertThatThrownBy)"
main_unchanged "$CW_DIR" 0c0f90e19cf07d1e
mutants "$CW_DIR" 7
summary
