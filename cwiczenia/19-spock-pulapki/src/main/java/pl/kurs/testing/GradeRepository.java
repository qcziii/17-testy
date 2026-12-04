package pl.kurs.testing;

import java.util.List;

public interface GradeRepository {

    List<Grade> findByStudent(String studentId);
}
