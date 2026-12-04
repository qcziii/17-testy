#!/usr/bin/env bash
# Check for exercise 10-test-czy-kod (the description is printed below)
# Run: ./cwiczenia/10-test-czy-kod/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 10-test-czy-kod: Czerwony test: błąd w teście czy w kodzie?"
run_tests "$CW_DIR"
min_tests 16 "(przypadków testowych nie usuwamy)"
if [ "$(src_hash "$CW_DIR" .sedzia)" = "3f13f50d11d6fa06" ]; then ok "Test sędziowski w .sedzia/ bez zmian"; else bad "Test sędziowski w .sedzia/ został zmieniony (git checkout -- .sedzia)"; fi
judge "$CW_DIR" TicketPricingReferenceTest
mutants "$CW_DIR" 6
summary
