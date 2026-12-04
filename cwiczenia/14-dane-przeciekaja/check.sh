#!/usr/bin/env bash
# Check for exercise 14-dane-przeciekaja (the description is printed below)
# Run: ./cwiczenia/14-dane-przeciekaja/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 14-dane-przeciekaja: Dane przeciekają między testami"
echo "  Klasy testowe alfabetycznie:"
run_tests "$CW_DIR" -Dsurefire.runOrder=alphabetical
min_tests 4 "(testów nie usuwamy)"
echo
echo "  Klasy testowe w odwrotnej kolejności:"
run_tests "$CW_DIR" -Dsurefire.runOrder=reversealphabetical
echo
echo "  Metody w losowej kolejności (seed 7):"
run_tests "$CW_DIR" -Dsurefire.runOrder=alphabetical '-Djunit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random' -Djunit.jupiter.execution.order.random.seed=7
echo
forbid_test "$CW_DIR" '@DirtiesContext|@TestMethodOrder|@TestClassOrder|@Order\(' "Bez @DirtiesContext i wymuszania kolejności: dane sprzątamy, a nie restartujemy aplikację"
main_unchanged "$CW_DIR" f58912854ebe7d37
mutants "$CW_DIR" 4
summary
