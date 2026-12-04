#!/usr/bin/env bash
# Shared functions for the exercises' check.sh scripts.
# Require bash, Maven (mvn) and Java 21. On Windows: Git Bash. Testcontainers exercises also need Docker.

PASS=0
FAIL=0
LAST_TOTAL=0    # number of tests in the last run_tests
LAST_FAILED=0   # number of failed tests in the last run_tests

ok()  { echo "  [OK]   $1"; PASS=$((PASS+1)); }
bad() { echo "  [FAIL] $1"; FAIL=$((FAIL+1)); }
info() { echo "  ...    $1"; }

# Turns XML entities from the surefire report into plain characters.
xml_decode() {
  sed -e 's/&#10;/\n/g' -e 's/&#13;//g' -e 's/&quot;/"/g' -e "s/&apos;/'/g" \
      -e 's/&lt;/</g' -e 's/&gt;/>/g' -e 's/&amp;/\&/g'
}

# print_results <reports dir> <prefix>
# Prints one line per test from the surefire XML reports. Sets LAST_TOTAL and LAST_FAILED.
print_results() {
  local reports=$1 prefix=$2 status name msg
  LAST_TOTAL=0; LAST_FAILED=0
  while IFS=$'\t' read -r status name msg; do
    name=$(printf '%s' "$name" | xml_decode)
    LAST_TOTAL=$((LAST_TOTAL+1))
    if [ "$status" = "OK" ]; then
      ok "$prefix$name"
    elif [ "$status" = "SKIP" ]; then
      bad "$prefix$name (test pominięty: @Disabled / @Ignore? Testów nie wyłączamy)"
      LAST_FAILED=$((LAST_FAILED+1))
    else
      bad "$prefix$name"
      LAST_FAILED=$((LAST_FAILED+1))
      printf '%s\n' "$msg" | xml_decode | sed '/^[[:space:]]*$/d' | head -8 | sed 's/^/           /'
    fi
  done < <(cat "$reports"/TEST-*.xml | awk '
    /<testcase / {
      name = ""; if (match($0, /name="[^"]*"/)) name = substr($0, RSTART + 6, RLENGTH - 7)
      # Spock reports a data-driven feature twice: every iteration ("feature iteration") and then the feature itself
      skip = (prevRaw != "" && index(prevRaw, name " ") == 1); prevRaw = name
      if (skip) { inCase = ($0 !~ /\/>[[:space:]]*$/); skipCase = 1; next }
      skipCase = 0
      # Spock unrolled feature: "template #x ... iteration name" -> keep only the iteration name
      if (name ~ /#/) {
        n = split(name, w, " ")
        if (n % 2 == 0) {
          first = ""; for (i = 1; i <= n / 2; i++) first = first " " w[i]
          if (first ~ /#/) { name = w[n / 2 + 1]; for (i = n / 2 + 2; i <= n; i++) name = name " " w[i] }
        }
      }
      st = "OK"; msg = ""
      if ($0 ~ /\/>[[:space:]]*$/) { print st "\t" name "\t"; inCase = 0 } else { inCase = 1 }
      next
    }
    skipCase { if (/<\/testcase>/) { inCase = 0; skipCase = 0 } next }
    inCase && /<skipped/ { st = "SKIP" }
    inCase && /<(failure|error)[ >]/ {
      st = "FAIL"
      type = ""; if (match($0, /type="[^"]*"/)) type = substr($0, RSTART + 6, RLENGTH - 7)
      if (match($0, /message="[^"]*"/)) {
        msg = substr($0, RSTART + 9, RLENGTH - 10)
        # Not an assertion failure but an exception: show its type too.
        if (type != "" && type !~ /AssertionFailedError|MultipleFailuresError|AssertionError|ConditionNotSatisfiedError/) msg = type ": " msg
      }
      else if (type != "") msg = "wyjątek " type " (bez komunikatu)"
      else msg = "(brak komunikatu, szczegóły w target/surefire-reports)"
    }
    # Spring context did not start: the real reason is the deepest "Caused by" in the stack trace.
    inCase && /^Caused by: / { cause = substr($0, 12) }
    inCase && /<\/testcase>/ {
      if (msg ~ /Failed to load ApplicationContext/ && cause != "") {
        gsub(/ defined in (file|class path resource) \[[^]]*\]/, "", cause)
        msg = "Kontekst Springa nie wystartował. Przyczyna: " cause
      } else if (msg ~ /ApplicationContext failure threshold/) {
        msg = "Kontekst Springa nie wystartował (przyczyna w pierwszym teście powyżej)"
      }
      print st "\t" name "\t" msg; inCase = 0; cause = ""
    }
  ')
}

# print_build_error <dir> <log>: explains why there are no test reports at all.
print_build_error() {
  local dir=$1 log=$2
  if grep -q 'COMPILATION ERROR' "$log"; then
    bad "Projekt się nie kompiluje. Błędy kompilacji:"
    sed -n '/COMPILATION ERROR/,/Failed to execute goal/p' "$log" \
      | grep -vE 'COMPILATION ERROR|Failed to execute goal|^\[INFO\]' \
      | sed -e "s#$dir/##g" -e 's#\\#/#g' | head -12 | sed 's/^/           /'
  elif grep -qE 'Compilation failure|startup failed' "$log"; then
    bad "Testy w Groovy (Spock) się nie kompilują:"
    grep -E '\.groovy|unable to resolve|expecting|Unexpected' "$log" | grep -v 'Failed to execute goal' \
      | sed -e "s#$dir/##g" -e 's#\\#/#g' -e 's/^\[ERROR\] *//' | head -12 | sed 's/^/           /'
  elif grep -qE 'BUILD SUCCESS|No tests (were executed|to run)|Tests run: 0,' "$log"; then
    bad "Nie uruchomiono żadnego testu. Czy klasa testowa kończy się na Test/Tests/Spec i ma metody z @Test?"
  elif ! grep -q 'T E S T S' "$log"; then
    bad "Maven nie doszedł do testów. Ostatnie błędy Mavena:"
    grep -E '^\[ERROR\]' "$log" | grep -vE 'Re-run Maven|Help 1|^\[ERROR\] *$|-> \[Help|For more information|full stack trace|full debug logging|http://cwiki' \
      | head -12 | sed 's/^/           /'
  else
    bad "Nie uruchomiono żadnego testu. Czy klasa testowa kończy się na Test/Tests/Spec i ma metody z @Test?"
  fi
}

# run_tests <exercise dir> [extra mvn arguments...]
# Compiles the exercise and runs its tests (mvn test), then prints the result of each test.
# Returns 0 when there were tests and all of them passed.
run_tests() {
  local dir log reports
  dir=$(cd "$1" && pwd); shift
  log="$dir/target/check-mvn.log"
  reports="$dir/target/surefire-reports"
  mkdir -p "$dir/target"
  rm -rf "$reports"
  info "kompilacja i testy (mvn test), pierwsze uruchomienie pobiera zależności"
  (cd "$dir" && mvn -B test "$@" > "$log" 2>&1)
  LAST_TOTAL=0; LAST_FAILED=0
  if ! ls "$reports"/TEST-*.xml > /dev/null 2>&1; then
    print_build_error "$dir" "$log"
    echo "           (pełny log: target/check-mvn.log w katalogu ćwiczenia)"
    return 1
  fi
  print_results "$reports" ""
  if [ "$LAST_TOTAL" -eq 0 ]; then
    bad "Nie uruchomiono żadnego testu. Czy klasa testowa kończy się na Test/Tests/Spec i ma metody z @Test?"
    return 1
  fi
  if grep -q 'Surefire is going to kill self fork JVM' "$log"; then
    bad "Po testach JVM nie chciała się zamknąć: Surefire czekał 30 s i ją zabił (coś przy zamykaniu kontekstu czeka na bazę, której już nie ma)"
    return 1
  fi
  [ "$LAST_FAILED" -eq 0 ]
}

# min_tests <n> <what>: the last run_tests must have run at least n tests.
min_tests() {
  if [ "$LAST_TOTAL" -ge "$1" ]; then ok "Liczba testów: $LAST_TOTAL (wymagane co najmniej $1) $2"
  else bad "Liczba testów: $LAST_TOTAL, a wymagane co najmniej $1 $2"; fi
}

# src_hash <exercise dir> [subdir]: fingerprint of the files in src/main (line endings ignored).
src_hash() {
  local sub=${2:-src/main}
  (cd "$1" && find "$sub" -type f 2>/dev/null | LC_ALL=C sort | while IFS= read -r f; do
     printf '%s\n' "$f"; tr -d '\r' < "$f"; done) | sha256sum | cut -c1-16
}

# main_unchanged <exercise dir> <expected hash> [subdir]: the student must not change the code under test.
main_unchanged() {
  local what=${3:-src/main}
  if [ "$(src_hash "$1" "$what")" = "$2" ]; then ok "Kod w $what bez zmian (poprawiamy testy, nie kod)"
  else bad "Kod w $what został zmieniony, a w tym ćwiczeniu zmieniasz tylko testy (git diff -- $what pokaże co, git checkout -- $what cofnie)"; fi
}

# require_test <exercise dir> <grep -E pattern> <description>: the tests must use a construct.
require_test() {
  if grep -rqE "$2" "$1/src/test" 2>/dev/null; then ok "$3"; else bad "$3"; fi
}

# forbid_test <exercise dir> <grep -E pattern> <description>: the tests must NOT use a construct.
forbid_test() {
  local hits
  hits=$(grep -rnE "$2" "$1/src/test" 2>/dev/null | sed -e "s#$1/##")
  if [ -n "$hits" ]; then
    bad "$3"
    printf '%s\n' "$hits" | head -5 | sed 's/^/           /'
  else
    ok "$3"
  fi
}

# make_work <exercise dir> <name>: a copy of the exercise in target/<name>, buildable on its own.
make_work() {
  local dir=$1 work="$1/target/$2"
  rm -rf "$work"; mkdir -p "$work"
  sed 's#<relativePath>../../pom.xml</relativePath>#<relativePath>../../../../pom.xml</relativePath>#' "$dir/pom.xml" > "$work/pom.xml"
  cp -r "$dir/src" "$work/src"
  echo "$work"
}

# mutants <exercise dir> [expected number of mutants] [extra mvn arguments...]
# Mutation testing: every directory in .mutanty/ holds a deliberately broken version of the code
# (files that replace the originals) and opis.txt describing the bug. The student's tests are run
# against each mutant: good tests FAIL on a mutant ("kill" it). A mutant that survives = a bug the tests miss.
mutants() {
  local dir work m name desc log expected
  dir=$(cd "$1" && pwd)
  expected=${2:-}
  shift; [ $# -gt 0 ] && shift
  if [ "$LAST_TOTAL" -eq 0 ] || [ "$LAST_FAILED" -ne 0 ]; then
    bad "Sprawdzenie mutantami pominięte: najpierw wszystkie testy muszą przechodzić na poprawnym kodzie"
    return
  fi
  local count; count=$(ls -d "$dir"/.mutanty/*/ 2>/dev/null | wc -l)
  if [ -n "$expected" ] && [ "$count" -ne "$expected" ]; then
    bad "Brakuje mutantów w .mutanty/ (jest $count, powinno być $expected). Przywróć katalog: git checkout -- .mutanty"
    return
  fi
  echo
  echo "  Mutanty: Twoje testy uruchamiane na celowo zepsutych wersjach kodu ($count). Każdy błąd ma zostać wykryty."
  work=$(make_work "$dir" mutacje)
  for m in "$dir"/.mutanty/*/; do
    name=$(basename "$m")
    desc=$(tr -d '\r' < "$m/opis.txt")
    rm -rf "$work/src" "$work/target/surefire-reports"; cp -r "$dir/src" "$work/src"
    cp -r "$m/src/." "$work/src/"
    log="$dir/target/mutant-$name.log"
    if (cd "$work" && mvn -B test -Dsurefire.timeout=240 "$@" > "$log" 2>&1); then
      bad "NIE wykryto błędu: $desc"
    else
      ok "Wykryto błąd: $desc"
    fi
  done
}

# judge <exercise dir> <test class>: runs the read-only reference test from .sedzia/ against the code.
judge() {
  local dir work saved_total=$LAST_TOTAL saved_failed=$LAST_FAILED
  dir=$(cd "$1" && pwd)
  echo
  echo "  Test sędziowski (.sedzia/, nie zmieniaj go): czy kod działa zgodnie ze specyfikacją z ZADANIE.md"
  work=$(make_work "$dir" sedzia)
  cp -r "$dir/.sedzia/src/." "$work/src/"
  (cd "$work" && mvn -B test -Dtest="$2" -Dsurefire.failIfNoSpecifiedTests=false > "$dir/target/sedzia.log" 2>&1)
  if ! ls "$work"/target/surefire-reports/TEST-*.xml > /dev/null 2>&1; then
    print_build_error "$work" "$dir/target/sedzia.log"
    echo "           (pełny log: target/sedzia.log w katalogu ćwiczenia)"
  else
    print_results "$work/target/surefire-reports" "Sędzia: "
  fi
  # the next checks (mutants) look at the student's own test run, not at the judge's
  LAST_TOTAL=$saved_total; LAST_FAILED=$saved_failed
}

# max_contexts <exercise dir> <n>: how many times a Spring context was started during the last run_tests.
max_contexts() {
  local count
  count=$(cat "$1"/target/surefire-reports/*-output.txt 2>/dev/null | grep -cE 'Started [A-Za-z0-9_$]+ in [0-9.,]+ seconds')
  if [ "$count" -le "$2" ] && [ "$count" -gt 0 ]; then ok "Kontekst Springa uruchomiony $count raz(y) (dozwolone: $2)"
  else bad "Kontekst Springa uruchomiony $count raz(y), a powinien najwyżej $2 (każde uruchomienie to kilka sekund)"; fi
}

# require_docker: Testcontainers needs a running Docker.
require_docker() {
  if docker info > /dev/null 2>&1; then ok "Docker działa"
  else bad "Docker nie działa (docker info zwraca błąd). Uruchom Docker Desktop i spróbuj ponownie."; summary; fi
}

summary() {
  echo
  echo "Wynik: $PASS OK, $FAIL FAIL"
  if [ "$FAIL" -eq 0 ] && [ "$PASS" -gt 0 ]; then
    echo "WYNIK: wszystkie sprawdzenia przeszły"
    exit 0
  else
    echo "WYNIK: są błędy"
    exit 1
  fi
}
