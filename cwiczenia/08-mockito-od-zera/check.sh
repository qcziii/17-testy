#!/usr/bin/env bash
# Check for exercise 08-mockito-od-zera (the description is printed below)
# Run: ./cwiczenia/08-mockito-od-zera/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 08-mockito-od-zera: Mockito od zera: składanie i anulowanie zamówień"
run_tests "$CW_DIR"
min_tests 8
require_test "$CW_DIR" '@Mock|mock\(' "Zależności są mockami Mockito (@Mock albo mock())"
require_test "$CW_DIR" 'verify\(' "Testy sprawdzają wywołania (verify)"
require_test "$CW_DIR" 'never\(\)|verifyNoInteractions|verifyNoMoreInteractions' "Testy sprawdzają, że czegoś NIE wywołano (never(), verifyNoInteractions)"
require_test "$CW_DIR" 'ArgumentCaptor|@Captor' "Testy przechwytują argument (ArgumentCaptor)"
main_unchanged "$CW_DIR" c0017294408cdb15
mutants "$CW_DIR" 8
summary
