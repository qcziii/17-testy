#!/usr/bin/env bash
# Check for exercise 03-assertj (the description is printed below)
# Run: ./cwiczenia/03-assertj/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 03-assertj: AssertJ: katalog biblioteki"
run_tests "$CW_DIR"
min_tests 8
require_test "$CW_DIR" 'import static org.assertj.core.api.Assertions' "Testy używają AssertJ (assertThat z org.assertj)"
forbid_test "$CW_DIR" 'org\.junit\.jupiter\.api\.Assertions' "Testy nie używają asercji JUnit (Assertions.assertEquals itd.), tylko AssertJ"
require_test "$CW_DIR" 'extracting|containsExactly' "Testy sprawdzają listy przez extracting / containsExactly"
require_test "$CW_DIR" 'assertThatThrownBy|assertThatExceptionOfType|assertThatIllegalStateException' "Wyjątki sprawdzane po AssertJ-owemu (assertThatThrownBy)"
main_unchanged "$CW_DIR" 6794cbac2138e689
mutants "$CW_DIR" 8
summary
