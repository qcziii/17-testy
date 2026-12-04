#!/usr/bin/env bash
# Check for exercise 04-czerwone-testy-dobry-kod (the description is printed below)
# Run: ./cwiczenia/04-czerwone-testy-dobry-kod/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 04-czerwone-testy-dobry-kod: Czerwone testy, dobry kod (BigDecimal, double, zbiory, wyjątki)"
run_tests "$CW_DIR"
min_tests 8 "(testów nie usuwamy)"
main_unchanged "$CW_DIR" c0c5717b3ba09227
mutants "$CW_DIR" 8
summary
