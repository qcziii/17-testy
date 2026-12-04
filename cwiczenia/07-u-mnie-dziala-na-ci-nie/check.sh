#!/usr/bin/env bash
# Check for exercise 07-u-mnie-dziala-na-ci-nie (the description is printed below)
# Run: ./cwiczenia/07-u-mnie-dziala-na-ci-nie/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 07-u-mnie-dziala-na-ci-nie: U mnie działa, na CI nie (czas, strefa, Locale, ścieżki)"
echo "  Środowisko 1: Twoje ustawienia systemu"
run_tests "$CW_DIR"
min_tests 6 "(testów nie usuwamy)"
echo
echo "  Środowisko 2: serwer CI w strefie UTC+14 (Pacific/Kiritimati), język en_US"
run_tests "$CW_DIR" '-DargLine=-Duser.timezone=Pacific/Kiritimati -Duser.language=en -Duser.country=US'
echo
echo "  Środowisko 3: serwer CI w strefie UTC-12 (Etc/GMT+12), język ja_JP"
run_tests "$CW_DIR" '-DargLine=-Duser.timezone=Etc/GMT+12 -Duser.language=ja -Duser.country=JP'
echo
forbid_test "$CW_DIR" '\\\\' "Ścieżki w testach bez ukośników Windows (\\\\)"
forbid_test "$CW_DIR" 'systemUTC|systemDefaultZone|LocalDate\.now\(\)|Locale\.getDefault' "Testy nie zależą od zegara systemowego ani od domyślnego Locale"
main_unchanged "$CW_DIR" fe3d013d0de202b3
mutants "$CW_DIR" 5 '-DargLine=-Duser.timezone=Pacific/Kiritimati -Duser.language=en -Duser.country=US'
summary
