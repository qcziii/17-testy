#!/usr/bin/env bash
# Check for exercise 15-kontekst-startuje-za-czesto (the description is printed below)
# Run: ./cwiczenia/15-kontekst-startuje-za-czesto/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 15-kontekst-startuje-za-czesto: Kontekst Springa startuje za często"
run_tests "$CW_DIR" -Dsurefire.runOrder=alphabetical
min_tests 8 "(testów nie usuwamy)"
max_contexts "$CW_DIR" 1
forbid_test "$CW_DIR" '@DirtiesContext' "Bez @DirtiesContext (restart całej aplikacji tylko po to, żeby wyczyścić dane)"
main_unchanged "$CW_DIR" c2f8e4ceaf0f99f0
mutants "$CW_DIR" 3
summary
