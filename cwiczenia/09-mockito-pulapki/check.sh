#!/usr/bin/env bash
# Check for exercise 09-mockito-pulapki (the description is printed below)
# Run: ./cwiczenia/09-mockito-pulapki/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 09-mockito-pulapki: Pułapki Mockito"
run_tests "$CW_DIR"
min_tests 6 "(testów nie usuwamy)"
forbid_test "$CW_DIR" 'lenient|Strictness|@MockitoSettings' "Bez wyłączania ścisłych stubów (lenient(), Strictness.LENIENT): ostrzegają przed prawdziwymi błędami"
main_unchanged "$CW_DIR" d42063b0d0a1c921
mutants "$CW_DIR" 6
summary
