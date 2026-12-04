#!/usr/bin/env bash
# Check for exercise 02-testy-parametryzowane (the description is printed below)
# Run: ./cwiczenia/02-testy-parametryzowane/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 02-testy-parametryzowane: Testy parametryzowane: walidator PESEL"
run_tests "$CW_DIR"
min_tests 15 "(każdy zestaw danych testu parametryzowanego liczy się osobno)"
require_test "$CW_DIR" '@ParameterizedTest' "Testy używają @ParameterizedTest"
require_test "$CW_DIR" '@(CsvSource|MethodSource|CsvFileSource)' "Co najmniej jeden test bierze kilka argumentów naraz (@CsvSource albo @MethodSource)"
main_unchanged "$CW_DIR" 0a0bd8e0d09b32dd
mutants "$CW_DIR" 7
summary
