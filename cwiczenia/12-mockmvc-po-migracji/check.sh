#!/usr/bin/env bash
# Check for exercise 12-mockmvc-po-migracji (the description is printed below)
# Run: ./cwiczenia/12-mockmvc-po-migracji/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 12-mockmvc-po-migracji: MockMvc po migracji na Spring Boot 4"
run_tests "$CW_DIR"
min_tests 5 "(testów nie usuwamy)"
main_unchanged "$CW_DIR" 3beae6040e048b2c
mutants "$CW_DIR" 5
summary
