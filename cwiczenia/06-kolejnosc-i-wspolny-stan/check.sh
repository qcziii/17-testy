#!/usr/bin/env bash
# Check for exercise 06-kolejnosc-i-wspolny-stan (the description is printed below)
# Run: ./cwiczenia/06-kolejnosc-i-wspolny-stan/check.sh (from any directory).
CW_DIR=$(cd "$(dirname "$0")" && pwd)
source "$CW_DIR/../../scripts/lib.sh"
echo "Ćwiczenie 06-kolejnosc-i-wspolny-stan: Testy zależne od kolejności i wspólnego stanu"
RANDOM_ORDER='-Djunit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random'
echo "  Kolejność domyślna (klasy alfabetycznie):"
run_tests "$CW_DIR" -Dsurefire.runOrder=alphabetical
min_tests 8 "(testów nie usuwamy)"
for seed in 1 2 3; do
  if [ $seed = 2 ]; then classes=alphabetical; else classes=reversealphabetical; fi
  echo
  echo "  Kolejność losowa (seed $seed, klasy: $classes): te same testy, inna kolejność"
  run_tests "$CW_DIR" -Dsurefire.runOrder=$classes "$RANDOM_ORDER" -Djunit.jupiter.execution.order.random.seed=$seed
done
echo
forbid_test "$CW_DIR" '@TestMethodOrder|@TestClassOrder|@Order\(|@TestInstance' "Testy nie wymuszają kolejności (@TestMethodOrder, @Order, @TestInstance): mają być niezależne"
main_unchanged "$CW_DIR" 475e9e01f6cd4a58
mutants "$CW_DIR" 4
summary
