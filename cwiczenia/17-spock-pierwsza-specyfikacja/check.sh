#!/usr/bin/env bash
# Check for exercise 17-spock-pierwsza-specyfikacja (the description is printed below)
# Run: ./cwiczenia/17-spock-pierwsza-specyfikacja/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 17-spock-pierwsza-specyfikacja: Spock: pierwsza specyfikacja"
run_tests "$CW_DIR"
min_tests 10 "(każdy wiersz tabeli where: liczy się osobno)"
require_test "$CW_DIR" 'extends Specification' "Specyfikacja Spocka (klasa w Groovy, extends Specification)"
require_test "$CW_DIR" 'where:' "Testy oparte na danych (blok where: z tabelą)"
require_test "$CW_DIR" 'thrown\(' "Wyjątki sprawdzane przez thrown()"
forbid_test "$CW_DIR" '@Test|org\.junit' "Bez JUnit: tym razem tylko Spock"
main_unchanged "$CW_DIR" 43c330a05e5e5f26
mutants "$CW_DIR" 7
summary
