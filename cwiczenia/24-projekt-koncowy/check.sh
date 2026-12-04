#!/usr/bin/env bash
# Check for exercise 24-projekt-koncowy (the description is printed below)
# Run: ./cwiczenia/24-projekt-koncowy/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 24-projekt-koncowy: Projekt końcowy: wypożyczalnia sprzętu, wszystkie rodzaje testów"
require_docker
run_tests "$CW_DIR"
min_tests 12
require_test "$CW_DIR" 'extends Specification' "Jest specyfikacja Spocka (PriceCalculator)"
require_test "$CW_DIR" '@ExtendWith\(MockitoExtension|Mockito\.mock\(|= mock\(' "Jest test jednostkowy z Mockito (RentalService)"
require_test "$CW_DIR" '@WebMvcTest' "Jest test kontrolera @WebMvcTest (RentalController)"
require_test "$CW_DIR" 'PostgreSQLContainer' "Jest test integracyjny na PostgreSQL z Testcontainers (RentalRepository)"
main_unchanged "$CW_DIR" 6629c8c6fd256d6e
mutants "$CW_DIR" 9
summary
