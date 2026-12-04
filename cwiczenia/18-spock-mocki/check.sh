#!/usr/bin/env bash
# Check for exercise 18-spock-mocki (the description is printed below)
# Run: ./cwiczenia/18-spock-mocki/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 18-spock-mocki: Spock: mocki i interakcje"
run_tests "$CW_DIR"
min_tests 6
require_test "$CW_DIR" 'Mock\(|Stub\(' "Zależności to mocki Spocka (Mock() / Stub())"
require_test "$CW_DIR" '1 \* ' "Testy sprawdzają interakcje (1 * mock.metoda(...))"
require_test "$CW_DIR" '0 \* ' "Testy sprawdzają brak interakcji (0 * mock.metoda(...))"
require_test "$CW_DIR" '>>' "Stuby zwracają wartości (>>)"
forbid_test "$CW_DIR" 'Mockito|org\.junit' "Bez Mockito i JUnit: mocki Spocka"
main_unchanged "$CW_DIR" 14052932fe849ab9
mutants "$CW_DIR" 7
summary
