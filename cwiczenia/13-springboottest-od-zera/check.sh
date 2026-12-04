#!/usr/bin/env bash
# Check for exercise 13-springboottest-od-zera (the description is printed below)
# Run: ./cwiczenia/13-springboottest-od-zera/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 13-springboottest-od-zera: @SpringBootTest od zera: wypożyczalnia"
run_tests "$CW_DIR"
min_tests 7
require_test "$CW_DIR" '@SpringBootTest' "Test integracyjny z całym kontekstem (@SpringBootTest)"
forbid_test "$CW_DIR" '@MockitoBean|@MockBean|@WebMvcTest|Mockito' "Bez mocków: test integracyjny używa prawdziwego serwisu i bazy"
main_unchanged "$CW_DIR" 08cd4080743d43f5
mutants "$CW_DIR" 6
summary
