#!/usr/bin/env bash
# Check for exercise 11-mockmvc-od-zera (the description is printed below)
# Run: ./cwiczenia/11-mockmvc-od-zera/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 11-mockmvc-od-zera: MockMvc od zera: REST API książek"
run_tests "$CW_DIR"
min_tests 7
require_test "$CW_DIR" '@WebMvcTest' "Test kontrolera jest testem wycinka (@WebMvcTest)"
require_test "$CW_DIR" '@MockitoBean' "Serwis jest zastąpiony mockiem (@MockitoBean)"
require_test "$CW_DIR" 'jsonPath' "Testy sprawdzają treść JSON (jsonPath)"
main_unchanged "$CW_DIR" 384cc188dd7bb75e
mutants "$CW_DIR" 8
summary
