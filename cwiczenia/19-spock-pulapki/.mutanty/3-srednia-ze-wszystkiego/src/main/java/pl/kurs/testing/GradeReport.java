package pl.kurs.testing;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class GradeReport {

    private final GradeRepository grades;

    public GradeReport(GradeRepository grades) {
        this.grades = grades;
    }

    /** Average per subject, rounded HALF_UP to 2 decimal places; subjects in alphabetical order. */
    public Map<String, Double> averages(String studentId) {
        Map<String, List<Grade>> bySubject = grades.findByStudent(studentId).stream()
                .collect(Collectors.groupingBy(Grade::subject, TreeMap::new, Collectors.toList()));
        Map<String, Double> result = new TreeMap<>();
        bySubject.forEach((subject, list) -> {
            double avg = grades.findByStudent(studentId).stream().mapToInt(Grade::value).average().orElseThrow();
            result.put(subject, BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP).doubleValue());
        });
        return result;
    }

    /** Subjects with an average below 2.0, alphabetically. */
    public List<String> failingSubjects(String studentId) {
        return averages(studentId).entrySet().stream()
                .filter(e -> e.getValue() < 2.0)
                .map(Map.Entry::getKey)
                .toList();
    }

    /**
     * "BRAK PROMOCJI" when any subject is failing; otherwise "PROMOCJA Z WYRÓŻNIENIEM" when the average
     * of subject averages is at least 4.75, else "PROMOCJA". No grades at all: IllegalStateException.
     */
    public String certificate(String studentId) {
        Map<String, Double> averages = averages(studentId);
        if (averages.isEmpty()) {
            throw new IllegalStateException("Uczeń " + studentId + " nie ma ocen");
        }
        if (!failingSubjects(studentId).isEmpty()) {
            return "BRAK PROMOCJI";
        }
        double overall = averages.values().stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        return overall >= 4.75 ? "PROMOCJA Z WYRÓŻNIENIEM" : "PROMOCJA";
    }
}
