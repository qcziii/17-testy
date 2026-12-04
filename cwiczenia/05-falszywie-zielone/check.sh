#!/usr/bin/env bash
# Check for exercise 05-falszywie-zielone (the description is printed below)
# Run: ./cwiczenia/05-falszywie-zielone/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 05-falszywie-zielone: Fałszywie zielone testy"
run_tests "$CW_DIR"
min_tests 7 "(wszystkie testy z repo mają się uruchamiać)"
main_unchanged "$CW_DIR" d1b6c038978f326b
mutants "$CW_DIR" 6
summary
